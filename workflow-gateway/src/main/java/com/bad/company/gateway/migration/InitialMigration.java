package com.bad.company.gateway.migration;

import com.bad.company.gateway.entity.ActivityCancellationType;
import com.bad.company.gateway.entity.ActivityConfig;
import com.bad.company.gateway.entity.ActivityPriority;
import com.bad.company.gateway.entity.RetryConfig;
import com.bad.company.gateway.entity.WorkflowConfig;
import com.bad.company.gateway.enums.WorkflowIdConflictPolicy;
import com.bad.company.gateway.enums.WorkflowIdReusePolicy;
import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.domain.Sort;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@ChangeUnit(id = "init-video-processing-data-v3", order = "001", author = "architect")
public class InitialMigration {

    @Execution
    public void execution(MongoTemplate mongoTemplate) {
        createIndices(mongoTemplate);

        ActivityConfig audioTranscribe = saveActivity(mongoTemplate, "AUDIO_TRANSCRIBE", "AudioTranscribe", "audio-tasks");
        ActivityConfig videoDownload = saveActivity(mongoTemplate, "VIDEO_DOWNLOAD", "Download", "video-tasks");
        ActivityConfig videoWatermark = saveActivity(mongoTemplate, "VIDEO_WATERMARK", "Watermark", "video-tasks");
        ActivityConfig videoUpload = saveActivity(mongoTemplate, "VIDEO_UPLOAD", "Upload", "video-tasks");

        WorkflowConfig childWf = saveChildWorkflow(mongoTemplate, audioTranscribe);
        saveParentWorkflow(mongoTemplate, List.of(videoDownload, videoWatermark, videoUpload), childWf);
    }

    private void createIndices(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps("workflow_config")
                .ensureIndex(new Index().on("workflowName", Sort.Direction.ASC).unique());
        mongoTemplate.indexOps("activity_config")
                .ensureIndex(new Index().on("code", Sort.Direction.ASC).unique());
    }

    private ActivityConfig saveActivity(MongoTemplate mongoTemplate, String code, String type, String queue) {
        ActivityConfig config = new ActivityConfig();
        config.setCode(code);
        config.setActivityType(type);
        config.setTaskQueue(queue);

        // Timeouts
        config.setScheduleToCloseTimeout(Duration.ofMinutes(20));
        config.setStartToCloseTimeout(Duration.ofMinutes(10));

        // Policies & Retries
        config.setRetryPolicy(createDefaultRetry());
        config.setCancellationType(ActivityCancellationType.TRY_CANCEL);
        config.setPriority(createPriority(3));

        return mongoTemplate.save(config);
    }

    private WorkflowConfig saveChildWorkflow(MongoTemplate mongoTemplate, ActivityConfig activity) {
        WorkflowConfig wf = new WorkflowConfig();
        wf.setWorkflowName("AudioProcessingWorkflow");
        wf.setWorkflowCode("AUDIO_PROCESSING_WORKFLOW_V1");
        wf.setTaskQueue("audio-queue");
        wf.setWorkflowRunTimeout(Duration.ofMinutes(15));
        wf.setRetryPolicy(createDefaultRetry());
        wf.setActivities(List.of(activity));

        return mongoTemplate.save(wf);
    }

    private void saveParentWorkflow(MongoTemplate mongoTemplate, List<ActivityConfig> activities, WorkflowConfig childWf) {
        WorkflowConfig wf = new WorkflowConfig();
        wf.setWorkflowName("VideoProcessingWorkflow");
        wf.setWorkflowCode("VIDEO_PROCESSING_WORKFLOW_V1");
        wf.setNamespace("production");
        wf.setTaskQueue("video-queue");

        // Timeouts
        wf.setWorkflowExecutionTimeout(Duration.ofHours(2));
        wf.setWorkflowRunTimeout(Duration.ofHours(1));
        wf.setWorkflowTaskTimeout(Duration.ofSeconds(60));

        // Policies
        wf.setWorkflowIdReusePolicy(WorkflowIdReusePolicy.ALLOW_DUPLICATE);
        wf.setWorkflowIdConflictPolicy(WorkflowIdConflictPolicy.USE_EXISTING);

        // Metadata
        wf.setStaticSummary("Main video processing pipeline");
        wf.setDisableEagerExecution(true);
        wf.setMemo(Map.of("priority", "high", "department", "media"));

        // Ретраи и связи
        wf.setRetryPolicy(createDefaultRetry());
        wf.setActivities(activities);
        wf.setChildWorkflows(List.of(childWf));

        mongoTemplate.save(wf);
    }

    private ActivityPriority createPriority(int key) {
        ActivityPriority priority = new ActivityPriority();
        priority.setPriorityKey(key);
        return priority;
    }

    private RetryConfig createDefaultRetry() {
        RetryConfig retry = new RetryConfig();
        retry.setInitialInterval(Duration.ofSeconds(2));
        retry.setMaximumInterval(Duration.ofMinutes(10));
        retry.setBackoffCoefficient(2.0);
        retry.setMaximumAttempts(3);
        retry.setDoNotRetry(List.of("java.lang.NullPointerException"));
        return retry;
    }

    @RollbackExecution
    public void rollback(MongoTemplate mongoTemplate) {
        mongoTemplate.dropCollection("workflow_config");
        mongoTemplate.dropCollection("activity_config");
    }

}