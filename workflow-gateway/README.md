# Media Forge gateway

A dynamic media pipeline orchestration system powered by Temporal.io. This project enables the construction of complex Directed Acyclic Graphs (DAGs) 
without code recompilation by managing execution logic through database configurations.

## Orchestrator Architecture

The core component is **GenericDagWorkflow**. Its primary responsibility is managing the lifecycle of child workflows based on a dependency graph.
Key Mechanisms:

* **Event-Driven Loop**: The orchestrator enters a "sleep" state (Promise.anyOf), consuming zero resources until at least one of the stages completes.
* **Dynamic Invocation**: Utilizes UntypedChildWorkflowStub to launch any workflow registered in the system using its string-based name.
* **State Management**: A unified PipelineState object is passed between stages, accumulating execution results.

## Quick Start
### Infrastructure

Temporal Server and MongoDB are required.
Bash
```docker
cd docker
docker-compose -f docker-compose.yml -p coordinator-infra up -d
```

### Initiating a Process

The pipeline is triggered via a POST request. The workflowConfigCode refers to the schema ID stored in the database.
Bash

```bash
curl -X POST http://localhost:8080/api/v1/workflow/start \
-H "Content-Type: application/json" \
-d '{
  "workflowConfigCode": "MEDIA_FORGE_PIPELINE"
}'
```
### Adding a New Stage

To extend the pipeline (e.g., adding an AudioWatermark stage), follow these 3 steps:
1. Workflow Implementation

Create an interface and its implementation. The stage must accept and return a PipelineState.
```java
@WorkflowInterface
public interface WatermarkWorkflow {
    @WorkflowMethod
    PipelineState run(PipelineState state);
}
```
```java
@WorkflowImpl(taskQueues = "media-queue")
public class WatermarkWorkflowImpl implements WatermarkWorkflow {
    @Override
    public PipelineState run(PipelineState state) {
        // Business logic here...
        return state.withResult("WATERMARK_TASK", "path/to/result.mp3");
    }
}
```
    Note: The key in withResult ("WATERMARK_TASK") must strictly match the code field in the MongoDB configuration.

2. Worker Registration

Update your application.yml to include the new queue and class:
YAML
```yaml
spring:
  temporal:
    workers:
      - task-queue: media-queue
        workflow-classes:
          - com.bad.company.gateway.workflow.impl.WatermarkWorkflowImpl
```

3. MongoDB Configuration

Append the stage object to the stageList array of the corresponding pipeline:
```json
{
    "code": "WATERMARK_TASK",
    "workflowClass": "WatermarkWorkflow",
    "taskQueue": "media-queue",
    "dependsOn": ["AUDIO_TASK"]
}
```
