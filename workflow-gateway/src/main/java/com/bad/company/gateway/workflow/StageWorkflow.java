package com.bad.company.gateway.workflow;

import com.bad.company.gateway.dto.PipelineState;

public interface StageWorkflow {

    PipelineState execute(PipelineState state);

}
