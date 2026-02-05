package com.bad.company.gateway.workflow.impl;

import com.bad.company.gateway.activity.MediaTaskActivity;
import com.bad.company.gateway.dto.PipelineState;
import com.bad.company.gateway.workflow.VideoProcessingWorkflow;
import com.bad.company.media.generated.DownloadRequest;
import com.bad.company.media.generated.UploadRequest;
import com.bad.company.media.generated.WatermarkRequest;
import io.temporal.activity.ActivityOptions;
import io.temporal.failure.ApplicationFailure;
import io.temporal.spring.boot.WorkflowImpl;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;
import java.util.Map;

@WorkflowImpl(taskQueues = "video-queue")
public class VideoProcessingWorkflowImpl implements VideoProcessingWorkflow {

    private final MediaTaskActivity mediaActivity;

    private static final Logger log = Workflow.getLogger(VideoProcessingWorkflowImpl.class);

    public VideoProcessingWorkflowImpl() {
        this.mediaActivity = Workflow.newActivityStub(MediaTaskActivity.class,
                ActivityOptions.newBuilder()
                        .setTaskQueue("video-tasks")
                        .setStartToCloseTimeout(Duration.ofMinutes(10))
                        .build());
    }

    @Override
    public PipelineState execute(PipelineState state) {
        DownloadRequest downloadReq = state.asProto(DownloadRequest.class);

        if (downloadReq.getUrl().isEmpty()) {
            throw ApplicationFailure.newNonRetryableFailure("URL is missing", "INVALID_INPUT");
        }

        log.info("Starting video processing for: {}", downloadReq.getUrl());

        String s3Path = mediaActivity.download(downloadReq).getFilePath();
        mediaActivity.applyWatermark(WatermarkRequest.newBuilder().setFilePath(s3Path).build());
        mediaActivity.upload(UploadRequest.newBuilder().setFilePath(s3Path).build());

        log.info("Video processing finished. Path: {}", s3Path);

        return state.withResult("VIDEO_TASK", Map.of("s3Path", s3Path));
    }

}
