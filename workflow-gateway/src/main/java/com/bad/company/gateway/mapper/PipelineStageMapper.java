package com.bad.company.gateway.mapper;

import com.bad.company.gateway.dto.PipelineStage;
import lombok.experimental.UtilityClass;

import java.util.List;

@UtilityClass
public class PipelineStageMapper {

    public static PipelineStage mapStage(String code, String wfClass, String queue, List<String> dependsOn) {
        PipelineStage stage = new PipelineStage();
        stage.setCode(code);
        stage.setWorkflowClass(wfClass);
        stage.setTaskQueue(queue);
        stage.setDependsOn(dependsOn);
        return stage;
    }

}
