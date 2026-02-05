package com.bad.company.gateway.workflow.impl;

import com.bad.company.gateway.activity.MediaTaskActivity;
import com.bad.company.gateway.dto.PipelineState;
import com.bad.company.gateway.workflow.AudioProcessingWorkflow;
import com.bad.company.media.generated.TranscribeRequest;
import io.temporal.spring.boot.WorkflowImpl;
import io.temporal.workflow.Workflow;

import java.util.Map;

import com.bad.company.media.generated.TranscribeResponse;
import io.temporal.activity.ActivityOptions;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

@Slf4j
@WorkflowImpl(taskQueues = "audio-queue")
public class AudioProcessingWorkflowImpl implements AudioProcessingWorkflow {

    private static final String STAGE_CODE = "AUDIO_TASK";

    private final MediaTaskActivity mediaTaskActivity =
            Workflow.newActivityStub(
                    MediaTaskActivity.class,
                    ActivityOptions.newBuilder()
                            .setTaskQueue("audio-tasks")
                            .setStartToCloseTimeout(Duration.ofMinutes(15))
                            .build()
            );

    @Override
    public PipelineState execute(PipelineState state) {

        log.info("[{}] Starting audio transcription stage", STAGE_CODE);

        String s3Path = state.get("s3Path", String.class);
        if (s3Path == null) {
            throw new IllegalStateException(
                    "s3Path is required for AUDIO_STAGE"
            );
        }

        TranscribeResponse response =
                mediaTaskActivity.transcribeAudio(
                        TranscribeRequest.newBuilder()
                                .setFilePath(s3Path)
                                .build()
                );

        String transcript = response.getTranscript();

        log.info("[{}] Transcription completed", STAGE_CODE);

        return state.withResult(
                STAGE_CODE,
                Map.of(
                        "transcript", transcript
                )
        );
    }
}