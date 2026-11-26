package com.queryprocessing.algorithm.projection;

import com.queryprocessing.model.Department;
import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryMetrics;
import com.queryprocessing.model.QueryResult;
import com.queryprocessing.model.QueryStep;
import com.queryprocessing.util.QueryTimer;
import java.util.*;


// Algorithm: Implements Projection, Duplicate Elimination, and Set Operations.
// Chapter 18: Algorithms for Projection, Union, Intersection, Set Difference, Cartesian Product.

public class ProjectionAlgorithm {

    // ==================== Projection ====================
    public QueryResult project(List<Employee> data, String[] fields) {
        QueryResult result = new QueryResult(fields);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Projection");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Project", "Extracting columns: " + Arrays.toString(fields)));

        for (Employee e : data) {
            Object[] row = new Object[fields.length];
            for (int i = 0; i < fields.length; i++) {
                row[i] = e.getField(fields[i].toLowerCase());
                if (row[i] == null) row[i] = "";
            }
            result.addRow(row);
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(data.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("Simple column projection without duplicate removal.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Duplicate Elimination via Sorting ====================
    public QueryResult eliminateDuplicatesBySort(List<Employee> data, String[] fields) {
        QueryResult result = new QueryResult(fields);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Duplicate Elimination (Sort-based)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Project", "Extract columns: " + Arrays.toString(fields)));

        List<Object[]> projected = new ArrayList<>();
        for (Employee e : data)
            projected.add(projectRow(e, fields));

        result.addStep(new QueryStep(2, "Sort", "Sorting projected tuples to bring duplicates together"));
        projected.sort(Comparator.comparing((Object[] row) -> rowKey(row)));

        result.addStep(new QueryStep(3, "Scan", "Scanning sorted tuples and removing consecutive duplicates"));

        String prev = null;
        int dupsRemoved = 0;
        for (Object[] row : projected) {
            String key = rowKey(row);
            if (!key.equals(prev)) {
                result.addRow(row);
                prev = key;
            } else {
                dupsRemoved++;
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(data.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("Duplicates removed: " + dupsRemoved + ". Sort-based elimination: O(n log n).");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Duplicate Elimination via Hashing ====================
    public QueryResult eliminateDuplicatesByHash(List<Employee> data, String[] fields) {
        QueryResult result = new QueryResult(fields);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Duplicate Elimination (Hash-based)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Hash", "Building hash set on projected columns"));

        Set<String> seen = new HashSet<>();
        for (Employee e : data) {
            Object[] row = projectRow(e, fields);
            if (seen.add(rowKey(row)))
                result.addRow(row);
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(data.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("Hash-based: O(n) average. Good when hash table fits in memory.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== UNION ====================
    public QueryResult union(List<Employee> r, List<Employee> s, String[] fields) {
        QueryResult result = new QueryResult(fields);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("UNION (with duplicate elimination)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Union", "Combining R ∪ S with duplicate elimination"));
        Set<String> seen = new LinkedHashSet<>();
        addDistinct(r, fields, seen, result);
        addDistinct(s, fields, seen, result);

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(r.size() + s.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("R UNION S: duplicates removed. Use UNION ALL to keep all.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== UNION ALL ====================
    public QueryResult unionAll(List<Employee> r, List<Employee> s, String[] fields) {
        QueryResult result = new QueryResult(fields);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("UNION ALL (no duplicate elimination)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Union All", "Combining R and S, keeping all duplicates"));
        for (Employee e : r) result.addRow(projectRow(e, fields));
        for (Employee e : s) result.addRow(projectRow(e, fields));

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(r.size() + s.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("UNION ALL: no duplicate check → faster. Returns " + result.getRowCount() + " rows.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== INTERSECT ====================
    public QueryResult intersect(List<Employee> r, List<Employee> s, String[] fields) {
        QueryResult result = new QueryResult(fields);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("INTERSECT");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Build", "Building hash set from S"));
        Set<String> sKeys = buildKeySet(s, fields);

        result.addStep(new QueryStep(2, "Probe", "Probing S for each tuple in R"));
        Set<String> added = new HashSet<>();
        for (Employee e : r) {
            String key = buildKey(e, fields);
            if (sKeys.contains(key) && added.add(key)) {
                result.addRow(projectRow(e, fields));
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(r.size() + s.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("R ∩ S: returns tuples present in both R and S.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== SET DIFFERENCE ====================
    public QueryResult setDifference(List<Employee> r, List<Employee> s, String[] fields) {
        QueryResult result = new QueryResult(fields);
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("SET DIFFERENCE (R - S)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        Set<String> sKeys = buildKeySet(s, fields);
        result.addStep(new QueryStep(1, "Build", "Built hash set from S"));
        Set<String> added = new HashSet<>();
        for (Employee e : r) {
            String key = buildKey(e, fields);
            if (!sKeys.contains(key) && added.add(key)) {
                result.addRow(projectRow(e, fields));
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(r.size() + s.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("R - S: returns tuples in R but not in S.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== CARTESIAN PRODUCT ====================
    public QueryResult cartesianProduct(List<Employee> r, List<Department> s) {
        QueryResult result = new QueryResult(new String[]{
                "EmpID","EmpName","DeptID_E","Salary","DeptID_D","DeptName","Location"});
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Cartesian Product (R × S)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Cross Join",
                String.format("|R| × |S| = %d × %d = %d tuples", r.size(), s.size(), r.size() * s.size())));

        int maxR = Math.min(r.size(), 20), maxS = Math.min(s.size(), 10); // cap for display
        int count = 0;
        for (int a = 0; a < maxR; a++) {
            Employee e = r.get(a);
            for (int b = 0; b < maxS; b++) {
                Department d = s.get(b);
                result.addRow(new Object[]{
                    e.getEmpId(), e.getName(), e.getDeptId(),
                    String.format("%.0f", e.getSalary()),
                    d.getDeptId(), d.getDeptName(), d.getLocation()});
                count++;
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(r.size() + s.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost((int) Math.min(Integer.MAX_VALUE, (long) r.size() * s.size()));
        metrics.setAdditionalInfo(
                String.format("Cross product: %d×%d=%d tuples (showing first %d). Very expensive!",
                        r.size(), s.size(), r.size() * s.size(), count));
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Helpers ====================
    private void addDistinct(List<Employee> data, String[] fields, Set<String> seen, QueryResult result) {
        for (Employee e : data) {
            String key = buildKey(e, fields);
            if (seen.add(key)) result.addRow(projectRow(e, fields));
        }
    }

    private Set<String> buildKeySet(List<Employee> data, String[] fields) {
        Set<String> keys = new HashSet<>();
        for (Employee e : data) keys.add(buildKey(e, fields));
        return keys;
    }

    private String buildKey(Employee e, String[] fields) {
        return rowKey(projectRow(e, fields));
    }

    // Dùng ký tự điều khiển làm dấu phân cách để tránh nhầm khi giá trị chứa '|'
    private String rowKey(Object[] row) {
        StringBuilder sb = new StringBuilder();
        for (Object v : row)
            sb.append(v == null ? "" : v).append('\u0001');
        return sb.toString();
    }

    private Object[] projectRow(Employee e, String[] fields) {
        Object[] row = new Object[fields.length];
        for (int i = 0; i < fields.length; i++) {
            Object v = e.getField(fields[i].toLowerCase());
            row[i] = v == null ? "" : v;
        }
        return row;
    }
}