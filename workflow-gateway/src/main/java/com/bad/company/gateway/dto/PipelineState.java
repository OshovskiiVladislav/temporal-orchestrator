package com.bad.company.gateway.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.Message;
import com.google.protobuf.util.JsonFormat;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PipelineState implements Serializable {

    private final Map<String, Object> data;
    private final Set<String> completedStages;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public PipelineState() {
        this.data = new HashMap<>();
        this.completedStages = new HashSet<>();
    }

    private PipelineState(Map<String, Object> data, Set<String> completedStages) {
        this.data = data;
        this.completedStages = completedStages;
    }

    public boolean isStageCompleted(String stageCode) {
        return completedStages.contains(stageCode);
    }

    public boolean isCompleted(String stage) {
        return isStageCompleted(stage);
    }

    public <T> T get(String key, Class<T> type) {
        return type.cast(data.get(key));
    }

    public PipelineState withResult(String stageCode, String key, Object value) {
        Map<String, Object> newData = new HashMap<>(data);
        newData.put(key, value);

        Set<String> newCompleted = new HashSet<>(completedStages);
        newCompleted.add(stageCode);

        return new PipelineState(newData, newCompleted);
    }

    public PipelineState withResult(String stageCode, Map<String, Object> newValues) {
        Map<String, Object> merged = new HashMap<>(this.data);
        merged.putAll(newValues);

        Set<String> completed = new HashSet<>(this.completedStages);
        completed.add(stageCode);

        return new PipelineState(
                Collections.unmodifiableMap(merged),
                Collections.unmodifiableSet(completed)
        );
    }

    public PipelineState with(String key, Object value) {
        data.put(key, value);
        return this;
    }

    public PipelineState merge(PipelineState other) {
        this.data.putAll(other.data);
        this.completedStages.addAll(other.completedStages);
        return this;
    }

    public <T extends Message> T asProto(Class<T> protoClass) {
        try {
            String json = MAPPER.writeValueAsString(this.data);

            Message.Builder builder = (Message.Builder) protoClass.getMethod("newBuilder").invoke(null);
            JsonFormat.parser().ignoringUnknownFields().merge(json, builder);

            return protoClass.cast(builder.build());
        } catch (Exception e) {
            throw new RuntimeException("Failed to map PipelineState to Proto: " + protoClass.getName(), e);
        }
    }
}

