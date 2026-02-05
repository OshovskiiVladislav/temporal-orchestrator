package com.bad.company.gateway.service.impl;

import com.bad.company.gateway.dto.PipelineStage;
import com.bad.company.gateway.entity.PipelineConfig;
import com.bad.company.gateway.repository.PipelineConfigRepository;
import com.bad.company.gateway.service.PipelineConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class PipelineConfigServiceImpl implements PipelineConfigService {

    private final PipelineConfigRepository repository;

    @Override
    public List<PipelineStage> getStagesByCode(String pipelineCode) {
        return repository.findByPipelineCode(pipelineCode)
                .map(PipelineConfig::getStageList)
                .orElseThrow(() -> new NoSuchElementException("Pipeline not found: " + pipelineCode));
    }

}
