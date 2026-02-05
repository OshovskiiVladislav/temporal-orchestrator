package com.bad.company.gateway.workflow.impl;
import com.bad.company.gateway.activity.ConfigActivity;
import com.bad.company.gateway.dto.PipelineState;
import com.bad.company.gateway.dto.PipelineStage;
import com.bad.company.gateway.workflow.GenericDagWorkflow;
import io.temporal.activity.ActivityOptions;
import io.temporal.api.enums.v1.WorkflowIdReusePolicy;
import io.temporal.spring.boot.WorkflowImpl;
import io.temporal.workflow.*;
import org.slf4j.Logger;

import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@WorkflowImpl(taskQueues = "pipeline-orchestrator")
public class GenericDagWorkflowImpl implements GenericDagWorkflow {

    private static final Logger log = Workflow.getLogger(GenericDagWorkflowImpl.class);

    private final ConfigActivity configActivity = Workflow.newActivityStub(
            ConfigActivity.class,
            ActivityOptions.newBuilder()
                    .setStartToCloseTimeout(Duration.ofSeconds(10))
                    .setTaskQueue("coordinator-queue")
                    .build()
    );

    @Override
    public PipelineState run(String pipelineCode, PipelineState initialState) {

        List<PipelineStage> stages = configActivity.getPipelineStages(pipelineCode);

        PipelineState state = initialState;
        Map<String, Promise<PipelineState>> running = new HashMap<>();

        while (!allStagesCompleted(stages, state)) {

            for (PipelineStage stage : stages) {
                if (canRun(stage, state, running)) {
                    String workflowType = stage.getWorkflowClass();
                    ChildWorkflowStub child = Workflow.newUntypedChildWorkflowStub(
                            workflowType,
                            ChildWorkflowOptions.newBuilder()
                                    .setWorkflowId("stage-" + stage.getCode() + "-" + Workflow.randomUUID())
                                    .setWorkflowIdReusePolicy(WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE_FAILED_ONLY)
                                    .setTaskQueue(stage.getTaskQueue())
                                    .build()
                    );

                    log.info("Stage with workflow type '{}'", workflowType);

                    Promise<PipelineState> promise = child.executeAsync(PipelineState.class, state);
                    running.put(stage.getCode(), promise);
                }
            }

            if (running.isEmpty()) {
                throw new IllegalStateException("DAG deadlock!");
            }

            Promise.anyOf(running.values()).get();

            Iterator<Map.Entry<String, Promise<PipelineState>>> it = running.entrySet().iterator();
            while (it.hasNext()) {
                var entry = it.next();
                if (entry.getValue().isCompleted()) {
                    state = state.merge(entry.getValue().get());
                    it.remove();
                }
            }

        }

        return state;
    }

    private boolean canRun(PipelineStage stage, PipelineState state, Map<String, Promise<PipelineState>> running) {
        return !state.isStageCompleted(stage.getCode())
                && !running.containsKey(stage.getCode())
                && stage.getDependsOn().stream().allMatch(state::isStageCompleted);
    }

    private boolean allStagesCompleted(List<PipelineStage> stages, PipelineState state) {
        return stages.stream().allMatch(s -> state.isStageCompleted(s.getCode()));
    }

}
