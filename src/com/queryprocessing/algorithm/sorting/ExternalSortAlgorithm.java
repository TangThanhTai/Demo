package com.queryprocessing.algorithm.sorting;

import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryMetrics;
import com.queryprocessing.model.QueryResult;
import com.queryprocessing.model.QueryStep;
import com.queryprocessing.util.QueryTimer;
import java.util.*;


// Algorithm: External Sort-Merge algorithm (Chapter 18).
// Simulates disk-based sorting with configurable buffer blocks.
// Note: "blocks" here are simulated in-memory lists; actual I/O cost is
// estimated.

public class ExternalSortAlgorithm {

    private final int bufferBlocks; // Number of available buffer blocks (B)
    private final int blockSize; // Records per block

    public ExternalSortAlgorithm(int bufferBlocks, int blockSize) {
        this.bufferBlocks = Math.max(3, bufferBlocks);
        this.blockSize = Math.max(1, blockSize);
    }

    
    // Full external sort-merge simulation.
    // Phase 1: Create initial sorted runs.
    // Phase 2+: Merge passes until one sorted run remains.
    
    public QueryResult externalSortMerge(List<Employee> data, String sortField) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("External Sort-Merge");
        QueryTimer timer = new QueryTimer();
        timer.start();

        int n = data.size();
        int b = (int) Math.ceil((double) n / blockSize); // total blocks

        int[] stepNo = {1}; // bộ đếm bước dùng chung để số thứ tự luôn tăng dần
        result.addStep(new QueryStep(stepNo[0]++, "Setup",
                String.format("Total records=%d, Block size=%d, Total blocks=%d, Buffer blocks=%d",
                        n, blockSize, b, bufferBlocks)));

        // ---- Phase 1: Create initial sorted runs ----
        List<List<Employee>> runs = createInitialRuns(data, sortField, result, stepNo);
        int numInitialRuns = runs.size();

        result.addStep(new QueryStep(stepNo[0]++, "Phase 1 Done",
                String.format("Created %d initial sorted runs (each fits in %d buffer blocks)",
                        numInitialRuns, bufferBlocks)));

        // ---- Phase 2+: Merge passes ----
        int mergeOrder = bufferBlocks - 1; // We use 1 output buffer
        int passNum = 1;
        int totalIO = 2 * b; // Phase 1 reads + writes

        while (runs.size() > 1) {
            List<List<Employee>> nextRuns = new ArrayList<>();
            result.addStep(new QueryStep(stepNo[0]++, "Merge Pass " + passNum,
                    String.format("Merging %d runs with degree %d", runs.size(), mergeOrder)));

            for (int i = 0; i < runs.size(); i += mergeOrder) {
                List<List<Employee>> batch = runs.subList(i, Math.min(i + mergeOrder, runs.size()));
                List<Employee> merged = mergeRuns(batch, sortField);
                nextRuns.add(merged);

                StringBuilder sb = new StringBuilder();
                sb.append("Merged runs ").append(i + 1).append("-")
                        .append(Math.min(i + mergeOrder, runs.size()));
                sb.append(" → new run of ").append(merged.size()).append(" records");
                result.addStep(new QueryStep(stepNo[0]++, "  Merge Group", sb.toString()));
            }

            runs = nextRuns;
            totalIO += 2 * b;
            passNum++;
        }

        // Final sorted result
        List<Employee> sorted = runs.isEmpty() ? new ArrayList<>() : runs.get(0);
        for (Employee e : sorted)
            result.addRow(toRow(e));

        timer.stop();

        int numPasses = 1 + (passNum - 1);
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(n);
        metrics.setRecordsReturned(sorted.size());
        metrics.setPasses(numPasses);
        metrics.setEstimatedIOCost(totalIO);
        metrics.setAdditionalInfo(
                String.format("Initial runs: %d | Merge order: %d | Merge passes: %d\n" +
                        "Estimated I/O = 2b * (1 + [log_{B-1}([b/B])]) = 2×%d×%d = %d\n" +
                        "NOTE: This is theoretical I/O cost. Actual Java execution time reflects in-memory operations.",
                        numInitialRuns, mergeOrder, passNum - 1, b, numPasses, totalIO));

        result.setMetrics(metrics);
        result.addStep(new QueryStep(stepNo[0]++, "Complete",
                String.format("Sort complete. %d records sorted. Estimated I/O cost: %d block accesses.",
                        sorted.size(), totalIO)));
        return result;
    }

    private List<List<Employee>> createInitialRuns(List<Employee> data, String field, QueryResult result,
            int[] stepNo) {
        List<List<Employee>> runs = new ArrayList<>();
        int runSize = bufferBlocks * blockSize; // records per initial run

        for (int i = 0; i < data.size(); i += runSize) {
            List<Employee> chunk = new ArrayList<>(data.subList(i, Math.min(i + runSize, data.size())));
            chunk.sort((a, b) -> compareField(a, field, b));
            runs.add(chunk);

            StringBuilder sb = new StringBuilder("Run " + runs.size() + " [");
            for (int j = 0; j < Math.min(5, chunk.size()); j++) {
                sb.append(getFieldValue(chunk.get(j), field));
                if (j < Math.min(5, chunk.size()) - 1)
                    sb.append(", ");
            }
            if (chunk.size() > 5)
                sb.append(", ...");
            sb.append("] (").append(chunk.size()).append(" records)");

            result.addStep(new QueryStep(stepNo[0]++, "Run " + runs.size(), sb.toString()));
        }
        return runs;
    }

    private List<Employee> mergeRuns(List<List<Employee>> runGroup, String field) {
        // K-way merge using priority queue
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> {
            Employee ea = runGroup.get(a[0]).get(a[1]);
            Employee eb = runGroup.get(b[0]).get(b[1]);
            int c = compareField(ea, field, eb);
            return c != 0 ? c : Integer.compare(a[0], b[0]); // ổn định: hòa thì ưu tiên run đứng trước
        });

        for (int i = 0; i < runGroup.size(); i++) {
            if (!runGroup.get(i).isEmpty()) {
                pq.offer(new int[] { i, 0 });
            }
        }

        List<Employee> merged = new ArrayList<>();
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            merged.add(runGroup.get(cur[0]).get(cur[1]));
            cur[1]++;
            if (cur[1] < runGroup.get(cur[0]).size()) {
                pq.offer(cur);
            }
        }
        return merged;
    }

    private int compareField(Employee a, String field, Employee b) {
        Object va = a.getField(field.toLowerCase());
        Object vb = b.getField(field.toLowerCase());
        if (va instanceof Number && vb instanceof Number) {
            return Double.compare(((Number) va).doubleValue(), ((Number) vb).doubleValue());
        }
        return String.valueOf(va).compareTo(String.valueOf(vb));
    }

    private Object getFieldValue(Employee e, String field) {
        return e.getField(field.toLowerCase());
    }

    private Object[] toRow(Employee e) {
        return new Object[] { e.getEmpId(), e.getName(), e.getDepartment(),
                e.getDeptId(), String.format("%.0f", e.getSalary()), e.getAge(), e.getCity() };
    }

    private String[] getColumns() {
        return new String[] { "EmpID", "Name", "Department", "DeptID", "Salary", "Age", "City" };
    }

    public int getBufferBlocks() {
        return bufferBlocks;
    }

    public int getBlockSize() {
        return blockSize;
    }
}