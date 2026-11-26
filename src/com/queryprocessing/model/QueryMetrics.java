package com.queryprocessing.model;


// Model: Metrics collected during query execution.
// Tracks performance indicators for algorithm comparison.

public class QueryMetrics {
    private long executionTimeNs;
    private int comparisons;
    private int recordsScanned;
    private int recordsReturned;
    private int intermediateResults;
    private int estimatedIOCost;
    private int passes;
    private String algorithmName;
    private String additionalInfo;

    public QueryMetrics() {
        this.executionTimeNs = 0;
        this.comparisons = 0;
        this.recordsScanned = 0;
        this.recordsReturned = 0;
        this.intermediateResults = 0;
        this.estimatedIOCost = 0;
        this.passes = 0;
        this.algorithmName = "N/A";
        this.additionalInfo = "";
    }

    public long getExecutionTimeNs() { return executionTimeNs; }
    public double getExecutionTimeMs() { return executionTimeNs / 1_000_000.0; }
    public int getComparisons() { return comparisons; }
    public int getRecordsScanned() { return recordsScanned; }
    public int getRecordsReturned() { return recordsReturned; }
    public int getIntermediateResults() { return intermediateResults; }
    public int getEstimatedIOCost() { return estimatedIOCost; }
    public int getPasses() { return passes; }
    public String getAlgorithmName() { return algorithmName; }
    public String getAdditionalInfo() { return additionalInfo; }

    public void setExecutionTimeNs(long executionTimeNs) { this.executionTimeNs = executionTimeNs; }
    public void setComparisons(int comparisons) { this.comparisons = comparisons; }
    public void setRecordsScanned(int recordsScanned) { this.recordsScanned = recordsScanned; }
    public void setRecordsReturned(int recordsReturned) { this.recordsReturned = recordsReturned; }
    public void setIntermediateResults(int intermediateResults) { this.intermediateResults = intermediateResults; }
    public void setEstimatedIOCost(int estimatedIOCost) { this.estimatedIOCost = estimatedIOCost; }
    public void setPasses(int passes) { this.passes = passes; }
    public void setAlgorithmName(String algorithmName) { this.algorithmName = algorithmName; }
    public void setAdditionalInfo(String additionalInfo) { this.additionalInfo = additionalInfo; }

    public void incrementComparisons() { this.comparisons++; }
    public void incrementRecordsScanned() { this.recordsScanned++; }

    public String getSummary() {
        return String.format(
            "Algorithm: %s\n" +
            "Execution Time: %.3f ms\n" +
            "Records Scanned: %d\n" +
            "Records Returned: %d\n" +
            "Comparisons: %d\n" +
            "Estimated I/O Cost (blocks): %d\n" +
            "Passes: %d\n" +
            "Intermediate Results: %d\n" +
            "%s",
            algorithmName,
            getExecutionTimeMs(),
            recordsScanned,
            recordsReturned,
            comparisons,
            estimatedIOCost,
            passes,
            intermediateResults,
            additionalInfo.isEmpty() ? "" : "Info: " + additionalInfo
        );
    }

    @Override
    public String toString() {
        return String.format("Metrics{algo='%s', time=%.3fms, scanned=%d, returned=%d}",
                algorithmName, getExecutionTimeMs(), recordsScanned, recordsReturned);
    }
}
