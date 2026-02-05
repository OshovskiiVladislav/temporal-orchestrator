package com.bad.company.gateway.migration;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;

import com.bad.company.gateway.entity.PipelineConfig;
import com.bad.company.gateway.dto.PipelineStage;

import java.util.List;

import static com.bad.company.gateway.mapper.PipelineStageMapper.mapStage;
import static com.bad.company.gateway.workflow.AudioProcessingWorkflow.AUDIO_PROCESSING_WORKFLOW;
import static com.bad.company.gateway.workflow.VideoProcessingWorkflow.VIDEO_PROCESSING_WORKFLOW;

@ChangeUnit(id = "init-media-pipeline", order = "005", author = "architect")
public class MediaPipelineMigration {

    @Execution
    public void execution(MongoTemplate mongoTemplate) {
        PipelineConfig config = new PipelineConfig();
        config.setPipelineCode("MEDIA_FORGE_PIPELINE");

        PipelineStage video = mapStage(
                "VIDEO_TASK",
                VIDEO_PROCESSING_WORKFLOW,
                "video-queue",
                List.of()
        );

        PipelineStage audio = mapStage(
                "AUDIO_TASK",
                AUDIO_PROCESSING_WORKFLOW,
                "audio-queue",
                List.of("VIDEO_TASK")
        );

        config.setStageList(List.of(video, audio));
        mongoTemplate.save(config);
    }

    @RollbackExecution
    public void rollback(MongoTemplate mongoTemplate) {
        mongoTemplate.remove(new Query(Criteria.where("pipelineCode").is("MEDIA_FORGE_PIPELINE")), PipelineConfig.class);
    }

}
