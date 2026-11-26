package com.queryprocessing.model;

// Model: Represents a single step in a query processing algorithm.
// Used to record intermediate states for visualization.

public class QueryStep {
    private int stepNumber;
    private String phase;
    private String description;
    private String dataSnapshot;
    private int recordsProcessed;

    public QueryStep(int stepNumber, String phase, String description, String dataSnapshot, int recordsProcessed) {
        this.stepNumber = stepNumber;
        this.phase = phase;
        this.description = description;
        this.dataSnapshot = dataSnapshot;
        this.recordsProcessed = recordsProcessed;
    }

    public QueryStep(int stepNumber, String phase, String description) {
        this(stepNumber, phase, description, "", 0);
    }

    public int getStepNumber() { return stepNumber; }
    public String getPhase() { return phase; }
    public String getDescription() { return description; }
    public String getDataSnapshot() { return dataSnapshot; }
    public int getRecordsProcessed() { return recordsProcessed; }

    public void setDataSnapshot(String dataSnapshot) { this.dataSnapshot = dataSnapshot; }
    public void setRecordsProcessed(int recordsProcessed) { this.recordsProcessed = recordsProcessed; }

    @Override
    public String toString() {
        return String.format("[Step %d | %s] %s", stepNumber, phase, description);
    }
}
