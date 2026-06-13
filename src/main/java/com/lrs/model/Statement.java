package com.lrs.model;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public class Statement {

    private UUID id;
    private String actorId;
    private String actorName;
    private String verbId;
    private String objectId;
    private Map<String, Object> extensions;
    private OffsetDateTime timestamp;
    private int shardKey;

    public Statement() {}

    public Statement(String actorId, String actorName,
                     String verbId, String objectId) {
        this.actorId   = actorId;
        this.actorName = actorName;
        this.verbId    = verbId;
        this.objectId  = objectId;
        this.timestamp = OffsetDateTime.now();
    }

    public UUID getId()                          { return id; }
    public void setId(UUID id)                   { this.id = id; }
    public String getActorId()                   { return actorId; }
    public void setActorId(String actorId)       { this.actorId = actorId; }
    public String getActorName()                 { return actorName; }
    public void setActorName(String actorName)   { this.actorName = actorName; }
    public String getVerbId()                    { return verbId; }
    public void setVerbId(String verbId)         { this.verbId = verbId; }
    public String getObjectId()                  { return objectId; }
    public void setObjectId(String objectId)     { this.objectId = objectId; }
    public Map<String, Object> getExtensions()   { return extensions; }
    public void setExtensions(Map<String, Object> e) { this.extensions = e; }
    public OffsetDateTime getTimestamp()         { return timestamp; }
    public void setTimestamp(OffsetDateTime t)   { this.timestamp = t; }
    public int getShardKey()                     { return shardKey; }
    public void setShardKey(int shardKey)        { this.shardKey = shardKey; }
}
