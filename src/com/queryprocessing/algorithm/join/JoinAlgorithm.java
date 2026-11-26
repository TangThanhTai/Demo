package com.queryprocessing.algorithm.join;

import com.queryprocessing.model.Department;
import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryMetrics;
import com.queryprocessing.model.QueryResult;
import com.queryprocessing.model.QueryStep;
import com.queryprocessing.util.QueryTimer;
import java.util.*;

// Algorithm: Implements multiple join algorithms from Chapter 18.
// J1: Nested-Loop, J2: Index-Based NL, J3: Sort-Merge, J4: Hash Join, J5:
// Hybrid Hash

public class JoinAlgorithm {

    // ==================== J1: Nested-Loop Join ====================
    public QueryResult nestedLoopJoin(List<Employee> outer, List<Department> inner,
            String joinType) {
        QueryResult result = new QueryResult(getJoinColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("J1 - Nested-Loop Join (" + joinType + ")");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Setup",
                String.format("Outer (Employee): %d records, Inner (Department): %d records",
                        outer.size(), inner.size())));

        Set<Integer> matchedInner = new HashSet<>();
        int comparisons = 0;

        for (Employee e : outer) {
            boolean matched = false;
            for (Department d : inner) {
                comparisons++;
                if (e.getDeptId() == d.getDeptId()) {
                    result.addRow(joinRow(e, d));
                    matchedInner.add(d.getDeptId());
                    matched = true;
                }
            }
            // LEFT OUTER: add unmatched outer rows
            if (!matched && (joinType.equals("LEFT") || joinType.equals("FULL"))) {
                result.addRow(joinRowNullDept(e));
            }
        }

        // RIGHT OUTER: add unmatched inner rows
        if (joinType.equals("RIGHT") || joinType.equals("FULL")) {
            for (Department d : inner) {
                if (!matchedInner.contains(d.getDeptId())) {
                    result.addRow(joinRowNullEmp(d));
                }
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setComparisons(comparisons);
        metrics.setRecordsScanned(outer.size() + inner.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(outer.size() * inner.size()); // O(|R|*|S|) blocks
        metrics.setAdditionalInfo("""
                                  Brute force O(n*m). For each outer record, scan entire inner table.
                                  Cost = b_R + (n_R * b_S) block accesses (where b = number of blocks).""");
        result.setMetrics(metrics);

        result.addStep(new QueryStep(2, "Complete",
                String.format("Nested-Loop done. %d comparisons, %d result rows.",
                        comparisons, result.getRowCount())));
        return result;
    }

    // ==================== J2: Index-Based Nested-Loop Join ====================
    public QueryResult indexBasedNLJoin(List<Employee> outer, List<Department> inner) {
        QueryResult result = new QueryResult(getJoinColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("J2 - Index-Based Nested-Loop Join");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Build hash index on inner table (Department.deptId)
        Map<Integer, Department> index = new HashMap<>();
        for (Department d : inner)
            index.put(d.getDeptId(), d);

        result.addStep(new QueryStep(1, "Build Index", "Hash index built on Department.deptId"));

        int comparisons = 0;
        for (Employee e : outer) {
            comparisons++;
            Department d = index.get(e.getDeptId());
            if (d != null) {
                result.addRow(joinRow(e, d));
            }
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setComparisons(comparisons);
        metrics.setRecordsScanned(outer.size() + inner.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(outer.size() + inner.size());
        metrics.setAdditionalInfo("""
                                  Index on inner table reduces inner scan to O(1) lookup per outer record.
                                  Cost \u2248 b_R + n_R * index_lookup_cost.""");
        result.setMetrics(metrics);
        result.addStep(new QueryStep(2, "Complete",
                String.format("Index-NL done. %d lookups, %d results.", comparisons, result.getRowCount())));
        return result;
    }

    // ==================== J3: Sort-Merge Join ====================
    public QueryResult sortMergeJoin(List<Employee> empList, List<Department> deptList) {
        QueryResult result = new QueryResult(getJoinColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("J3 - Sort-Merge Join");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Sort phase
        List<Employee> sortedEmp = new ArrayList<>(empList);
        sortedEmp.sort(Comparator.comparingInt(Employee::getDeptId));

        List<Department> sortedDept = new ArrayList<>(deptList);
        sortedDept.sort(Comparator.comparingInt(Department::getDeptId));

        result.addStep(new QueryStep(1, "Sort", "Both relations sorted on join attribute (deptId)"));

        // Merge phase
        int i = 0, j = 0, comparisons = 0;
        while (i < sortedEmp.size() && j < sortedDept.size()) {
            comparisons++;
            int empDept = sortedEmp.get(i).getDeptId();
            int deptId = sortedDept.get(j).getDeptId();

            if (empDept == deptId) {
                // Collect all matching employees for this dept
                int iStart = i;
                while (i < sortedEmp.size() && sortedEmp.get(i).getDeptId() == deptId) {
                    result.addRow(joinRow(sortedEmp.get(i), sortedDept.get(j)));
                    i++;
                }
                i = iStart;
                j++;
                while (j < sortedDept.size() && sortedDept.get(j).getDeptId() == empDept) {
                    int k = iStart;
                    while (k < sortedEmp.size() && sortedEmp.get(k).getDeptId() == empDept) {
                        result.addRow(joinRow(sortedEmp.get(k), sortedDept.get(j)));
                        k++;
                    }
                    j++;
                }
                while (i < sortedEmp.size() && sortedEmp.get(i).getDeptId() == empDept)
                    i++;
            } else if (empDept < deptId) {
                i++;
            } else {
                j++;
            }
        }

        timer.stop();
        // Sắp xếp RIÊNG từng quan hệ: n*log2(n) + m*log2(m)
        int sortCost = (int) (nLog2(empList.size()) + nLog2(deptList.size()));
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setComparisons(comparisons);
        metrics.setRecordsScanned(empList.size() + deptList.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(sortCost + empList.size() + deptList.size());
        metrics.setAdditionalInfo("""
                                  Sort cost + Merge cost (single pass after sorting).
                                  Best when both relations are already sorted or nearly sorted.""");
        result.setMetrics(metrics);
        result.addStep(new QueryStep(2, "Complete",
                String.format("Sort-Merge done. %d comparisons, %d results.", comparisons, result.getRowCount())));
        return result;
    }

    // ==================== J4: Hash Join ====================
    public QueryResult hashJoin(List<Employee> empList, List<Department> deptList) {
        QueryResult result = new QueryResult(getJoinColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("J4 - Hash Join");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // ---- Phase 1: Partition ----
        int numPartitions = 5;
        List<List<Employee>> empPartitions = new ArrayList<>();
        List<List<Department>> deptPartitions = new ArrayList<>();
        for (int i = 0; i < numPartitions; i++) {
            empPartitions.add(new ArrayList<>());
            deptPartitions.add(new ArrayList<>());
        }

        for (Employee e : empList) {
            int p = Math.floorMod(Integer.hashCode(e.getDeptId()), numPartitions);
            empPartitions.get(p).add(e);
        }
        for (Department d : deptList) {
            int p = Math.floorMod(Integer.hashCode(d.getDeptId()), numPartitions);
            deptPartitions.get(p).add(d);
        }

        result.addStep(new QueryStep(1, "Partition",
                String.format("Phase 1: Partitioned into %d buckets using h1(deptId)", numPartitions)));

        // ---- Phase 2: Probe ----
        int comparisons = 0;
        for (int p = 0; p < numPartitions; p++) {
            // Build hash table on smaller partition (dept)
            Map<Integer, List<Department>> hashTable = new HashMap<>();
            for (Department d : deptPartitions.get(p)) {
                hashTable.computeIfAbsent(d.getDeptId(), k -> new ArrayList<>()).add(d);
            }

            // Probe with employee partition
            for (Employee e : empPartitions.get(p)) {
                comparisons++;
                List<Department> matches = hashTable.get(e.getDeptId());
                if (matches != null) {
                    for (Department d : matches) {
                        result.addRow(joinRow(e, d));
                    }
                }
            }

            result.addStep(new QueryStep(p + 2, "Probe Bucket " + (p + 1),
                    String.format("Bucket %d: %d employees, %d departments → %d matches so far",
                            p + 1, empPartitions.get(p).size(), deptPartitions.get(p).size(),
                            result.getRowCount())));
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setComparisons(comparisons);
        metrics.setRecordsScanned(empList.size() + deptList.size());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setEstimatedIOCost(3 * (empList.size() + deptList.size()));
        metrics.setAdditionalInfo("""
                                  Phase 1 (Partition) + Phase 2 (Build & Probe).
                                  Cost \u2248 3(b_R + b_S). Best for large tables with equi-join.""");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== J5: Hybrid Hash Join (simulated) ====================
    public QueryResult hybridHashJoin(List<Employee> empList, List<Department> deptList) {
        QueryResult result = new QueryResult(getJoinColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("J5 - Hybrid Hash Join");
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Keep partition 0 in memory, spill others
        int numPartitions = 4;
        Map<Integer, List<Department>> memoryBucket = new HashMap<>(); // partition 0 in "memory"
        List<List<Employee>> spilledEmpParts = new ArrayList<>();
        List<List<Department>> spilledDeptParts = new ArrayList<>();
        for (int i = 1; i < numPartitions; i++) {
            spilledEmpParts.add(new ArrayList<>());
            spilledDeptParts.add(new ArrayList<>());
        }

        result.addStep(new QueryStep(1, "Partition",
                "Phase 1: Partition 0 stays in memory buffer. Others spill to 'disk'."));

        for (Department d : deptList) {
            int p = Math.floorMod(Integer.hashCode(d.getDeptId()), numPartitions);
            if (p == 0) {
                memoryBucket.computeIfAbsent(d.getDeptId(), k -> new ArrayList<>()).add(d);
            } else {
                spilledDeptParts.get(p - 1).add(d);
            }
        }

        int comparisons = 0;
        // Probe memory bucket first
        for (Employee e : empList) {
            int p = Math.floorMod(Integer.hashCode(e.getDeptId()), numPartitions);
            if (p == 0) {
                comparisons++;
                List<Department> matches = memoryBucket.get(e.getDeptId());
                if (matches != null)
                    for (Department d : matches)
                        result.addRow(joinRow(e, d));
            } else {
                spilledEmpParts.get(p - 1).add(e);
            }
        }

        result.addStep(new QueryStep(2, "Memory Probe",
                "Partition 0 probed from memory: " + result.getRowCount() + " matches so far"));

        // Process spilled partitions
        for (int i = 0; i < spilledDeptParts.size(); i++) {
            Map<Integer, List<Department>> ht = new HashMap<>();
            for (Department d : spilledDeptParts.get(i))
                ht.computeIfAbsent(d.getDeptId(), k -> new ArrayList<>()).add(d);
            for (Employee e : spilledEmpParts.get(i)) {
                comparisons++;
                List<Department> matches = ht.get(e.getDeptId());
                if (matches != null)
                    for (Department d : matches)
                        result.addRow(joinRow(e, d));
            }
            result.addStep(new QueryStep(i + 3, "Spilled Partition " + (i + 1),
                    String.format("Processed spilled partition %d. Total results: %d", i + 1, result.getRowCount())));
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setComparisons(comparisons);
        metrics.setRecordsScanned(empList.size() + deptList.size());
        metrics.setRecordsReturned(result.getRowCount());
        // Hybrid: (3 - 2/k) * (b_R + b_S) vì 1/k dữ liệu không phải ghi/đọc lại đĩa
        metrics.setEstimatedIOCost((int) Math.round((3.0 - 2.0 / numPartitions) * (empList.size() + deptList.size())));
        metrics.setAdditionalInfo("""
                                  Hybrid: keeps first partition in memory \u2192 avoids one round of I/O.
                                  Saves ~1/k of total I/O cost compared to basic hash join (k = num partitions).""");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Helper Methods ====================
    private double nLog2(int n) {
        return n <= 1 ? 0 : n * (Math.log(n) / Math.log(2));
    }

    private Object[] joinRow(Employee e, Department d) {
        return new Object[] {
                e.getEmpId(), e.getName(), e.getDeptId(),
                String.format("%.0f", e.getSalary()), e.getAge(), e.getCity(),
                d.getDeptName(), d.getLocation(), String.format("%.0f", d.getBudget())
        };
    }

    private Object[] joinRowNullDept(Employee e) {
        return new Object[] { e.getEmpId(), e.getName(), e.getDeptId(),
                String.format("%.0f", e.getSalary()), e.getAge(), e.getCity(),
                "NULL", "NULL", "NULL" };
    }

    private Object[] joinRowNullEmp(Department d) {
        return new Object[] { "NULL", "NULL", d.getDeptId(), "NULL", "NULL", "NULL",
                d.getDeptName(), d.getLocation(), String.format("%.0f", d.getBudget()) };
    }

    private String[] getJoinColumns() {
        return new String[] { "EmpID", "EmpName", "DeptID", "Salary", "Age", "City",
                "DeptName", "Location", "Budget" };
    }
}