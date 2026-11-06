package com.apex.intranet.client.dto;

import java.io.Serializable;

public class AuditLogDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String timestamp;
    private String actor;
    private String action;
    private String targetResource;
    private String details;

    public AuditLogDTO() {
    }

    public AuditLogDTO(long id, String timestamp, String actor, String action, String targetResource, String details) {
        this.id = id;
        this.timestamp = timestamp;
        this.actor = actor;
        this.action = action;
        this.targetResource = targetResource;
        this.details = details;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getActor() {
        return actor;
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTargetResource() {
        return targetResource;
    }

    public void setTargetResource(String targetResource) {
        this.targetResource = targetResource;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
