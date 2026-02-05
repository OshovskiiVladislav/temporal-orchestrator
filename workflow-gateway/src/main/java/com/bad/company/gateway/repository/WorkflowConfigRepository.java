package com.bad.company.gateway.repository;

import com.bad.company.gateway.entity.WorkflowConfig;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WorkflowConfigRepository extends MongoRepository<WorkflowConfig, String> {

    Optional<WorkflowConfig> findByWorkflowCode(String workflowCode);

}
