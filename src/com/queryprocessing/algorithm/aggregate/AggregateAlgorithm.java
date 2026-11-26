package com.queryprocessing.algorithm.aggregate;

import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryMetrics;
import com.queryprocessing.model.QueryResult;
import com.queryprocessing.model.QueryStep;
import com.queryprocessing.util.QueryTimer;
import java.util.*;

/**
 * Algorithm: Implements aggregate operations (MIN, MAX, COUNT, SUM, AVG).
 * Methods: Table Scan, Sort-Based Grouping, Hash-Based Grouping.
 */
public class AggregateAlgorithm {

    // ==================== Table Scan Aggregation (no GROUP BY)
    // ====================
    public QueryResult tableScanAggregate(List<Employee> data, String field, String[] functions) {
        String[] cols = functions;
        QueryResult result = new QueryResult(cols);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Table Scan Aggregate");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Scan", "Full table scan to compute aggregates on: " + field));

        double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY, sum = 0;
        int count = 0;

        for (Employee e : data) {
            Object val = e.getField(field.toLowerCase());
            if (val instanceof Number number) {
                double d = number.doubleValue();
                min = Math.min(min, d);
                max = Math.max(max, d);
                sum += d;
                count++;
            }
        }

        Object[] row = new Object[functions.length];
        for (int i = 0; i < functions.length; i++) {
            switch (functions[i].toUpperCase()) {
                case "MIN":
                    row[i] = count > 0 ? String.format("%.2f", min) : "N/A";
                    break;
                case "MAX":
                    row[i] = count > 0 ? String.format("%.2f", max) : "N/A";
                    break;
                case "COUNT":
                    row[i] = count;
                    break;
                case "SUM":
                    row[i] = count > 0 ? String.format("%.2f", sum) : "N/A";
                    break;
                case "AVG":
                    row[i] = count > 0 ? String.format("%.2f", sum / count) : "N/A";
                    break;
                default:
                    row[i] = "?";
            }
        }
        result.addRow(row);

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(data.size());
        metrics.setRecordsReturned(1);
        metrics.setEstimatedIOCost(data.size());
        metrics.setAdditionalInfo("Full table scan required. O(n). No index used.");
        result.setMetrics(metrics);
        result.addStep(new QueryStep(2, "Done", String.format(
                "Scanned %d records. MIN=%.2f MAX=%.2f SUM=%.2f COUNT=%d AVG=%.2f",
                data.size(), count == 0 ? 0 : min,
                count == 0 ? 0 : max, sum, count, count > 0 ? sum / count : 0)));
        return result;
    }

    // ==================== Sort-Based Grouping ====================
    public QueryResult sortBasedGrouping(List<Employee> data, String groupByField, String aggField,
            String[] functions) {
        String[] cols = buildGroupCols(groupByField, functions);
        QueryResult result = new QueryResult(cols);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Sort-Based Grouping");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Sort by group key
        List<Employee> sorted = new ArrayList<>(data);
        sorted.sort((a, b) -> compareKeys(a.getField(groupByField.toLowerCase()),
                b.getField(groupByField.toLowerCase())));

        result.addStep(new QueryStep(1, "Sort", "Data sorted on GROUP BY key: " + groupByField));

        // Scan sorted data and collect groups
        String currentKey = null;
        double min = 0, max = 0, sum = 0;
        int count = 0;
        int stepIdx = 2;

        for (int i = 0; i < sorted.size(); i++) {
            String key = String.valueOf(sorted.get(i).getField(groupByField.toLowerCase()));
            double val = getNumericField(sorted.get(i), aggField);

            if (!key.equals(currentKey)) {
                if (currentKey != null) {
                    result.addRow(buildGroupRow(currentKey, min, max, sum, count, functions));
                    result.addStep(new QueryStep(stepIdx++, "Group",
                            String.format("Group '%s': count=%d, sum=%.2f, avg=%.2f", currentKey, count, sum,
                                    sum / count)));
                }
                currentKey = key;
                min = max = sum = val;
                count = 1;
            } else {
                min = Math.min(min, val);
                max = Math.max(max, val);
                sum += val;
                count++;
            }
        }
        if (currentKey != null) {
            result.addRow(buildGroupRow(currentKey, min, max, sum, count, functions));
            result.addStep(new QueryStep(stepIdx++, "Group",
                    String.format("Group '%s': count=%d, sum=%.2f, avg=%.2f", currentKey, count, sum, sum / count)));
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(data.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo(
                "Sort cost + single pass for grouping. Good when sort is already available (e.g., from join).");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Hash-Based Grouping ====================
    public QueryResult hashBasedGrouping(List<Employee> data, String groupByField, String aggField,
            String[] functions) {
        String[] cols = buildGroupCols(groupByField, functions);
        QueryResult result = new QueryResult(cols);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Hash-Based Grouping");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(
                new QueryStep(1, "Hash Partition", "Partitioning records into hash buckets by: " + groupByField));

        // Hash group-by
        Map<String, double[]> groups = new LinkedHashMap<>(); // key -> [min, max, sum, count]
        for (Employee e : data) {
            String key = String.valueOf(e.getField(groupByField.toLowerCase()));
            double val = getNumericField(e, aggField);
            if (!groups.containsKey(key)) {
                groups.put(key, new double[] { val, val, val, 1 });
            } else {
                double[] g = groups.get(key);
                g[0] = Math.min(g[0], val); // min
                g[1] = Math.max(g[1], val); // max
                g[2] += val; // sum
                g[3]++; // count
            }
        }

        result.addStep(new QueryStep(2, "Aggregate", "Computing aggregates within each hash bucket"));

        for (Map.Entry<String, double[]> entry : groups.entrySet()) {
            double[] g = entry.getValue();
            result.addRow(buildGroupRow(entry.getKey(), g[0], g[1], g[2], (int) g[3], functions));
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(data.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("Hash-based: O(n) average. Best when hash table fits in memory.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Helpers ====================
    private double getNumericField(Employee e, String field) {
        Object val = e.getField(field.toLowerCase());
        if (val instanceof Number number)
            return number.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(val));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private String[] buildGroupCols(String groupBy, String[] functions) {
        String[] cols = new String[1 + functions.length];
        cols[0] = groupBy;
        for (int i = 0; i < functions.length; i++)
            cols[i + 1] = functions[i];
        return cols;
    }

    private Object[] buildGroupRow(String key, double min, double max, double sum, int count, String[] functions) {
        Object[] row = new Object[1 + functions.length];
        row[0] = key;
        for (int i = 0; i < functions.length; i++) {
            switch (functions[i].toUpperCase()) {
                case "MIN":
                    row[i + 1] = String.format("%.2f", min);
                    break;
                case "MAX":
                    row[i + 1] = String.format("%.2f", max);
                    break;
                case "COUNT":
                    row[i + 1] = count;
                    break;
                case "SUM":
                    row[i + 1] = String.format("%.2f", sum);
                    break;
                case "AVG":
                    row[i + 1] = String.format("%.2f", count > 0 ? sum / count : 0);
                    break;
                default:
                    row[i + 1] = "?";
            }
        }
        return row;
    }

    private int compareKeys(Object x, Object y) {
        if (x instanceof Number && y instanceof Number)
            return Double.compare(((Number) x).doubleValue(), ((Number) y).doubleValue());
        return String.valueOf(x).compareTo(String.valueOf(y));
    }
}
