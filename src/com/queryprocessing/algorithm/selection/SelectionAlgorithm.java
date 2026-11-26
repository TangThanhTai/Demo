package com.queryprocessing.algorithm.selection;

import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryMetrics;
import com.queryprocessing.model.QueryResult;
import com.queryprocessing.model.QueryStep;
import com.queryprocessing.util.QueryTimer;
import java.util.*;

// Algorithm: Implements multiple selection strategies from Chapter 18.
// S1: Linear Search, S2: Binary Search, S3: Primary Index, S5: Clustering Index, S6: B+-Tree (secondary index).

public class SelectionAlgorithm {

    // ==================== S1: Linear Search ====================
    public QueryResult linearSearch(List<Employee> data, String field, String operator, String value) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("S1 - Linear Search");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Scan", "Starting full table scan from first record"));

        int step = 2 ;
        for (Employee e : data) {
            metrics.incrementComparisons();
            if (matches(e, field, operator, value)) {
                result.addRow(toRow(e));
                result.addStep(new QueryStep(step++, "Match", "Record found: " + e.getName()));
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(data.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(data.size()); // Full scan = b blocks
        metrics.setAdditionalInfo("Full table scan. Best for unsorted/unindexed data.");
        result.setMetrics(metrics);
        result.addStep(new QueryStep(step, "Done",
                "Linear scan complete. Examined all " + data.size() + " records, "
                        + result.getRowCount() + " matched."));
        return result;
    }

    // ==================== S2: Binary Search ====================
    public QueryResult binarySearch(List<Employee> data, String field, String value) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("S2 - Binary Search");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Sort first
        List<Employee> sorted = new ArrayList<>(data);
        sorted.sort((a, b) -> compareField(a, field, b));
        result.addStep(new QueryStep(1, "Sort", "Data sorted on field: " + field));

        int lo = 0, hi = sorted.size() - 1, step = 2;
        int scanned = 0;

        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            scanned++;
            metrics.incrementComparisons();
            int cmp = compareFieldValue(sorted.get(mid), field, value);
            result.addStep(new QueryStep(step++, "Compare",
                    String.format("Checking index %d (id=%d), value=%s", mid,
                            sorted.get(mid).getEmpId(), getFieldValue(sorted.get(mid), field))));
            if (cmp == 0) {
                // Collect all matching (duplicates)
                // Lùi về bản ghi đầu tiên trùng khớp rồi đọc xuôi (giữ đúng thứ tự)
                int first = mid;
                while (first > 0 && compareFieldValue(sorted.get(first - 1), field, value) == 0) {
                    first--;
                    scanned++;
                }
                for (int i = first; i < sorted.size()
                        && compareFieldValue(sorted.get(i), field, value) == 0; i++) {
                    result.addRow(toRow(sorted.get(i)));
                    if (i != mid) scanned++;
                }
                break;
            } else if (cmp < 0) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(scanned);
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(log2Ceil(data.size()));
        metrics.setAdditionalInfo("Requires sorted data. Cost: log2(b) block accesses.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== S3: Primary Index ====================
    public QueryResult primaryIndexSearch(List<Employee> data, int targetId) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("S3 - Primary Index (Simulated)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Simulate ordered index on empId
        List<Employee> sorted = new ArrayList<>(data);
        sorted.sort(Comparator.comparingInt(Employee::getEmpId));

        result.addStep(new QueryStep(1, "Index Lookup", "Looking up primary key empId=" + targetId));

        // Simulate index traversal (logarithmic)
        int steps = log2Ceil(data.size());
        int scanned = 0;

        // Binary search on primary key
        int lo = 0, hi = sorted.size() - 1;
        while (lo <= hi) {
            scanned++;
            int mid = (lo + hi) / 2;
            if (sorted.get(mid).getEmpId() == targetId) {
                result.addRow(toRow(sorted.get(mid)));
                result.addStep(new QueryStep(scanned + 1, "Found", "Primary key match at block " + mid));
                break;
            } else if (sorted.get(mid).getEmpId() < targetId) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(scanned);
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(steps + 1);
        metrics.setAdditionalInfo("Primary index on ordered key. Cost ~ log2(levels) + 1.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== S4: Clustering Index ====================
    public QueryResult clusteringIndexSearch(List<Employee> data, String field, String value) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("S5 - Clustering Index (Simulated)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        List<Employee> sorted = new ArrayList<>(data);
        sorted.sort((a, b) -> compareField(a, field, b));
        result.addStep(new QueryStep(1, "Index Lookup", "Clustering index on field: " + field));

        // Tìm bản ghi đầu tiên của cụm bằng tìm kiếm nhị phân (lower bound) qua clustering index
        int lo = 0, hi = sorted.size();
        int scanned = 0;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            scanned++;
            if (compareFieldValue(sorted.get(mid), field, value) < 0) lo = mid + 1;
            else hi = mid;
        }
        // Sau đó đọc liên tiếp các bản ghi cùng giá trị (chúng nằm kề nhau)
        for (int i = lo; i < sorted.size() && compareFieldValue(sorted.get(i), field, value) == 0; i++) {
            result.addRow(toRow(sorted.get(i)));
            scanned++;
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(scanned);
        metrics.setRecordsReturned(result.getRowCount());
        int estimated = log2Ceil(data.size()) + result.getRowCount();
        metrics.setEstimatedIOCost(estimated);
        metrics.setAdditionalInfo("Clustering index: records stored in key order. Contiguous retrieval.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== S6: B+-Tree Index ====================
    public QueryResult bPlusTreeSearch(List<Employee> data, String field, String value) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("S6 - B+-Tree Index (Simulated)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Simulate a B+-tree with TreeMap
        TreeMap<String, List<Employee>> index = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Employee e : data) {
            String key = keyOf(getFieldValue(e, field));
            index.computeIfAbsent(key, k -> new ArrayList<>()).add(e);
        }

        result.addStep(new QueryStep(1, "Build Index", "B+-Tree index built on " + field));
        result.addStep(new QueryStep(2, "Traverse", "Traversing B+-Tree to find key: " + value));

        int levels = (int) Math.ceil(Math.log(index.size() + 1) / Math.log(4)); // order-4 tree
        int scanned = 0;

        List<Employee> found = index.getOrDefault(normalizeKey(value), Collections.emptyList());
        for (Employee e : found) {
            result.addRow(toRow(e));
            scanned++;
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(Math.max(1, scanned));
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(levels + 1);
        metrics.setAdditionalInfo(
                String.format("B+-Tree levels=%d (simulated). Cost = tree height + leaf pointers.", levels));
        result.setMetrics(metrics);
        return result;
    }

    // ==================== S7: Bitmap Index ====================
    public QueryResult bitmapIndexSearch(List<Employee> data, String field, String value) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("S7 - Bitmap Index (Simulated)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Build bitmap
        Map<String, BitSet> bitmaps = new HashMap<>();
        for (int i = 0; i < data.size(); i++) {
            String key = keyOf(getFieldValue(data.get(i), field)).toLowerCase();
            bitmaps.computeIfAbsent(key, k -> new BitSet(data.size())).set(i);
        }

        result.addStep(new QueryStep(1, "Bitmap", "Bitmap index built for field: " + field));
        result.addStep(new QueryStep(2, "AND/OR", "Applying bitmap for value: " + value));

        BitSet match = bitmaps.getOrDefault(normalizeKey(value).toLowerCase(), new BitSet());
        int scanned = 0;
        for (int i = match.nextSetBit(0); i >= 0; i = match.nextSetBit(i + 1)) {
            result.addRow(toRow(data.get(i)));
            scanned++;
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(data.size());
        metrics.setRecordsReturned(scanned);
        metrics.setEstimatedIOCost((int) Math.ceil(data.size() / 32.0));
        metrics.setAdditionalInfo("Bitmap index: efficient for low-cardinality attributes. Bitwise AND/OR for conjunctive/disjunctive.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Conjunctive Selection ====================
    public QueryResult conjunctiveSearch(List<Employee> data, String field1, String val1,
                                          String field2, String val2) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Conjunctive Selection (AND)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Scan", "Applying condition: " + field1 + "=" + val1 + " AND " + field2 + "=" + val2));

        int scanned = 0;
        for (Employee e : data) {
            scanned++;
            metrics.incrementComparisons();
            if (matches(e, field1, "=", val1) && matches(e, field2, "=", val2)) {
                result.addRow(toRow(e));
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(scanned);
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(data.size());
        metrics.setAdditionalInfo("Conjunctive: apply most selective condition first to reduce candidates.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Disjunctive Selection ====================
    public QueryResult disjunctiveSearch(List<Employee> data, String field1, String val1,
                                          String field2, String val2) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Disjunctive Selection (OR)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Scan", "Applying condition: " + field1 + "=" + val1 + " OR " + field2 + "=" + val2));

        Set<Integer> addedIds = new HashSet<>();
        int scanned = 0;
        for (Employee e : data) {
            scanned++;
            if ((matches(e, field1, "=", val1) || matches(e, field2, "=", val2))
                    && addedIds.add(e.getEmpId())) {
                result.addRow(toRow(e));
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(scanned);
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(data.size());
        metrics.setAdditionalInfo("Disjunctive: typically requires linear scan unless all conditions are indexed.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Helpers ====================
    private boolean matches(Employee e, String field, String operator, String value) {
        Object fieldVal = e.getField(field.toLowerCase());
        if (fieldVal == null) return false;
        try {
            if (fieldVal instanceof Number) {
                double fv = ((Number) fieldVal).doubleValue();
                double v = Double.parseDouble(value);
                switch (operator) {
                    case "=": return fv == v;
                    case ">": return fv > v;
                    case "<": return fv < v;
                    case ">=": return fv >= v;
                    case "<=": return fv <= v;
                    case "!=": return fv != v;
                    case "contains": return String.valueOf(fieldVal).contains(value);
                }
            } else {
                String sv = fieldVal.toString();
                switch (operator) {
                    case "=" -> {
                        return sv.equalsIgnoreCase(value);
                    }
                    case "contains" -> {
                        return sv.toLowerCase().contains(value.toLowerCase());
                    }
                    case "!=" -> {
                        return !sv.equalsIgnoreCase(value);
                    }
                    case ">" -> {
                        return sv.compareToIgnoreCase(value) > 0;
                    }
                    case "<" -> {
                        return sv.compareToIgnoreCase(value) < 0;
                    }
                    case ">=" -> {
                        return sv.compareToIgnoreCase(value) >= 0;
                    }
                    case "<=" -> {
                        return sv.compareToIgnoreCase(value) <= 0;
                    }
                }
            }
        } catch (NumberFormatException ex) {
            return String.valueOf(fieldVal).equalsIgnoreCase(value);
        }
        return false;
    }

    private int compareField(Employee a, String field, Employee b) {
        Object va = a.getField(field.toLowerCase());
        Object vb = b.getField(field.toLowerCase());
        if (va instanceof Number && vb instanceof Number) {
            return Double.compare(((Number) va).doubleValue(), ((Number) vb).doubleValue());
        }
        return String.valueOf(va).compareToIgnoreCase(String.valueOf(vb));
    }

    private int compareFieldValue(Employee e, String field, String value) {
        Object va = e.getField(field.toLowerCase());
        if (va instanceof Number) {
            try {
                double d = Double.parseDouble(value);
                return Double.compare(((Number) va).doubleValue(), d);
            } catch (NumberFormatException ex) { }
        }
        return String.valueOf(va).compareToIgnoreCase(value);
    }

    private Object getFieldValue(Employee e, String field) {
        return e.getField(field.toLowerCase());
    }

    private int log2Ceil(int n) {
        return n <= 1 ? 0 : (int) Math.ceil(Math.log(n) / Math.log(2));
    }

    /** Chuẩn hoá giá trị người dùng nhập ("50000.0" -> "50000") để khớp với keyOf. */
    private String normalizeKey(String v) {
        String s = v == null ? "" : v.trim();
        if (s.matches("-?\\d+(\\.\\d+)?")) {
            double d = Double.parseDouble(s);
            return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
        }
        return s;
    }

    private String keyOf(Object v) {
    if (v instanceof Double d && d == Math.rint(d)) return String.valueOf(d.longValue());
    return String.valueOf(v);
}

    private Object[] toRow(Employee e) {
        return new Object[]{e.getEmpId(), e.getName(), e.getDepartment(),
                e.getDeptId(), String.format("%.0f", e.getSalary()), e.getAge(), e.getCity(), e.getProjectId()};
    }

    private String[] getColumns() {
        return new String[]{"EmpID", "Name", "Department", "DeptID", "Salary", "Age", "City", "ProjectID"};
    }
}