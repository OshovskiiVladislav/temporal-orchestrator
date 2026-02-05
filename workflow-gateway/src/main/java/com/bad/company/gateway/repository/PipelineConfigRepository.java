package com.bad.company.gateway.repository;

import com.bad.company.gateway.entity.PipelineConfig;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PipelineConfigRepository extends MongoRepository<PipelineConfig, String> {

    Optional<PipelineConfig> findByPipelineCode(String pipelineCode);

}