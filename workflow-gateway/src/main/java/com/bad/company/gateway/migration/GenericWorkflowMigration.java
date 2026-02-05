package com.bad.company.gateway.migration;

import com.bad.company.gateway.entity.WorkflowConfig;
import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

@ChangeUnit(
        id = "update-generic-dag-workflow-v1",
        order = "004",
        author = "architect"
)
public class GenericWorkflowMigration {

    @Execution
    public void execution(MongoTemplate mongoTemplate) {
        // Ищем конфиг нашего главного оркестратора
        WorkflowConfig wf = mongoTemplate.findOne(
                Query.query(Criteria.where("workflowCode").is("GENERIC_DAG_WORKFLOW")),
                WorkflowConfig.class
        );

        if (wf == null) {
            // Если его еще нет, создаем новый технический конфиг для оркестратора
            wf = new WorkflowConfig();
            wf.setWorkflowCode("GENERIC_DAG_WORKFLOW");
            wf.setWorkflowName("Universal DAG Orchestrator");
        }

        // Оркестратор должен слушать очередь управления пайплайнами
        wf.setTaskQueue("pipeline-orchestrator");

        mongoTemplate.save(wf);
    }

    @RollbackExecution
    public void rollback(MongoTemplate mongoTemplate) {
        mongoTemplate.remove(
                Query.query(Criteria.where("workflowCode").is("GENERIC_DAG_WORKFLOW")),
                WorkflowConfig.class
        );
    }

}