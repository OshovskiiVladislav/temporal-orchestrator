package com.bad.company.gateway.service.impl;

import com.bad.company.gateway.api.dto.WorkflowStartRequest;
import com.bad.company.gateway.dto.PipelineState;
import com.bad.company.gateway.service.WorkflowLauncherService;
import com.bad.company.gateway.workflow.GenericDagWorkflow;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowLauncherServiceImpl implements WorkflowLauncherService {

    private final WorkflowClient workflowClient;

    @Override
    public String startWorkflow(WorkflowStartRequest request) {
        // 1. Генерируем ID для отслеживания
        String workflowId = "dag-pipeline-" + UUID.randomUUID();

        // 2. Настраиваем опции запуска.
        // Важно: TaskQueue должна совпадать с тем, что мы прописали в @WorkflowImpl для GenericDagWorkflow
        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setWorkflowId(workflowId)
                .setTaskQueue("pipeline-orchestrator")
                .build();

        // 3. Создаем Stub для нашего универсального оркестратора
        GenericDagWorkflow workflow = workflowClient.newWorkflowStub(
                GenericDagWorkflow.class,
                options
        );

        // 4. Подготавливаем начальное состояние (пустое или с входными данными)
        PipelineState initialState = new PipelineState();
        // Можно прокинуть стартовые параметры, например URL видео из запроса
        initialState = initialState.with("url", "https://www.w3schools.com/html/mov_bbb.mp4");

        log.info("Starting Generic DAG Workflow [{}] for pipeline: {}",
                workflowId, request.getWorkflowConfigCode());

        // 5. Асинхронный старт
        // Первый аргумент — код пайплайна (напр. "MEDIA_FORGE_PIPELINE"), второй — стейт
        WorkflowClient.start(workflow::run, request.getWorkflowConfigCode(), initialState);

        return workflowId;
    }

}
