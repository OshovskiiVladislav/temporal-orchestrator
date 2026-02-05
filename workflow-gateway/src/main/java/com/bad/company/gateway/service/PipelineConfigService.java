package com.bad.company.gateway.service;

import com.bad.company.gateway.dto.PipelineStage;

import java.util.List;

public interface PipelineConfigService {

    List<PipelineStage> getStagesByCode(String pipelineCode);

}
