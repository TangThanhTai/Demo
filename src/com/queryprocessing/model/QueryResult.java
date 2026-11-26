package com.queryprocessing.model;

import java.util.ArrayList;
import java.util.List;

// Model: Holds the result of a query operation including data rows and metadata.

public class QueryResult {
    private String[] columnNames;
    private List<Object[]> rows;
    private QueryMetrics metrics;
    private List<QueryStep> steps;
    private String description;

    public QueryResult(String[] columnNames) {
        this.columnNames = columnNames;
        this.rows = new ArrayList<>();
        this.steps = new ArrayList<>();
        this.metrics = new QueryMetrics();
    }

    public void addRow(Object[] row) {
        rows.add(row);
    }

    public void addStep(QueryStep step) {
        steps.add(step);
    }

    public String[] getColumnNames() { return columnNames; }
    public List<Object[]> getRows() { return rows; }
    public QueryMetrics getMetrics() { return metrics; }
    public List<QueryStep> getSteps() { return steps; }
    public String getDescription() { return description; }
    public int getRowCount() { return rows.size(); }

    public void setColumnNames(String[] columnNames) { this.columnNames = columnNames; }
    public void setMetrics(QueryMetrics metrics) { this.metrics = metrics; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("QueryResult{rows=").append(rows.size());
        sb.append(", metrics=").append(metrics).append("}");
        return sb.toString();
    }
}
