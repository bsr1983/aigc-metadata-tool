package com.aigc.metadata.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * AIGC Metadata Model according to GB 45438-2025
 */
public class AIGCMetadata {
    private String Label;
    private String ContentProducer;
    private String ProduceID;
    private String ReservedCode1;
    private String ContentPropagator;
    private String PropagateID;
    private String ReservedCode2;

    public AIGCMetadata() {
        this.Label = "1";
        this.ReservedCode1 = "";
        this.ReservedCode2 = "";
    }

    public String getLabel() {
        return Label;
    }

    public void setLabel(String label) {
        Label = label;
    }

    public String getContentProducer() {
        return ContentProducer;
    }

    public void setContentProducer(String contentProducer) {
        ContentProducer = contentProducer;
    }

    public String getProduceID() {
        return ProduceID;
    }

    public void setProduceID(String produceID) {
        ProduceID = produceID;
    }

    public String getReservedCode1() {
        return ReservedCode1;
    }

    public void setReservedCode1(String reservedCode1) {
        ReservedCode1 = reservedCode1;
    }

    public String getContentPropagator() {
        return ContentPropagator;
    }

    public void setContentPropagator(String contentPropagator) {
        ContentPropagator = contentPropagator;
    }

    public String getPropagateID() {
        return PropagateID;
    }

    public void setPropagateID(String propagateID) {
        PropagateID = propagateID;
    }

    public String getReservedCode2() {
        return ReservedCode2;
    }

    public void setReservedCode2(String reservedCode2) {
        ReservedCode2 = reservedCode2;
    }

    /**
     * Convert to JSON string
     */
    public String toJson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }

    /**
     * Convert to compact JSON string (no formatting)
     */
    public String toCompactJson() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }

    @Override
    public String toString() {
        return toJson();
    }
}
