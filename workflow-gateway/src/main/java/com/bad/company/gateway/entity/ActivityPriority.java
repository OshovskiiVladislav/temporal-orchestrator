package com.bad.company.gateway.entity;

import lombok.Data;

@Data
public class ActivityPriority {

    /**
     * Priority key (1 is highest, default max is 5)
     */
    private int priorityKey;

}