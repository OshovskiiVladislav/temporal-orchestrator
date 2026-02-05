package com.bad.company.gateway.entity;

import com.bad.company.gateway.dto.PipelineStage;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "pipeline_configs")
public class PipelineConfig {

    @Id
    private String id;

    @Indexed(unique = true)
    private String pipelineCode;

    private List<PipelineStage> stageList;

}
