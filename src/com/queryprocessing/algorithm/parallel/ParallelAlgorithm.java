package com.queryprocessing.algorithm.parallel;

import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryMetrics;
import com.queryprocessing.model.QueryResult;
import com.queryprocessing.model.QueryStep;
import com.queryprocessing.util.QueryTimer;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;


// Algorithm: Parallel Query Processing simulation.
// Demonstrates Round-Robin, Range, Hash partitioning + parallel worker
// execution.
// Uses Java ExecutorService to simulate parallel workers.
// NOTE: This simulates parallel DB processing concepts; actual disk I/O is not
// involved.

public class ParallelAlgorithm {

    // ==================== Round-Robin Partitioning ====================
    public QueryResult roundRobinPartition(List<Employee> data, int numWorkers,
            String filterField, double filterValue) throws InterruptedException, ExecutionException {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Round-Robin Partitioning + Parallel Selection");
        numWorkers = Math.max(1, numWorkers);
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Distribute data round-robin
        List<List<Employee>> partitions = new ArrayList<>();
        for (int i = 0; i < numWorkers; i++)
            partitions.add(new ArrayList<>());
        for (int i = 0; i < data.size(); i++)
            partitions.get(i % numWorkers).add(data.get(i));

        result.addStep(new QueryStep(1, "Partition",
                String.format("Round-Robin: %d records → %d workers (each gets ~%d records)",
                        data.size(), numWorkers, data.size() / numWorkers)));

        // Show partition distribution
        for (int i = 0; i < numWorkers; i++) {
            result.addStep(new QueryStep(i + 2, "Worker " + (i + 1),
                    String.format("Worker %d receives %d records", i + 1, partitions.get(i).size())));
        }

        // Execute parallel selection
        ExecutorService executor = Executors.newFixedThreadPool(numWorkers);
        List<Future<List<Employee>>> futures = new ArrayList<>();
        AtomicInteger totalScanned = new AtomicInteger(0);

        for (int w = 0; w < numWorkers; w++) {
            final List<Employee> partition = partitions.get(w);
            final int workerNum = w + 1;
            futures.add(executor.submit(() -> {
                List<Employee> local = new ArrayList<>();
                for (Employee e : partition) {
                    totalScanned.incrementAndGet();
                    if (getNumeric(e, filterField) >= filterValue) {
                        local.add(e);
                    }
                }
                return local;
            }));
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        // Collect results
        for (int i = 0; i < futures.size(); i++) {
            List<Employee> workerResult = futures.get(i).get();
            for (Employee e : workerResult)
                result.addRow(toRow(e));
            result.addStep(new QueryStep(numWorkers + i + 2, "Result Worker " + (i + 1),
                    "Worker " + (i + 1) + " returned " + workerResult.size() + " records"));
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(totalScanned.get());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo(
                String.format("""
                        Round-Robin: uniform load distribution. Ideal for sequential scans.
                        Parallelism factor: %d workers. Architecture: Simulated with Java threads.""", numWorkers));
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Range Partitioning ====================
    public QueryResult rangePartition(List<Employee> data, int numWorkers,
            String partitionField, String filterField, double filterValue)
            throws InterruptedException, ExecutionException {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Range Partitioning + Parallel Selection");
        numWorkers = Math.max(1, numWorkers);
        QueryTimer timer = new QueryTimer();
        timer.start();

        // Sort to find range boundaries
        List<Employee> sorted = new ArrayList<>(data);
        sorted.sort((a, b) -> Double.compare(getNumeric(a, partitionField), getNumeric(b, partitionField)));
        if (sorted.isEmpty()) {
            result.addStep(new QueryStep(1, "Range Partition", "No data to partition"));
            timer.stop();
            metrics.setExecutionTimeNs(timer.getElapsedNs());
            result.setMetrics(metrics);
            return result;
        }
        int chunk = (int) Math.ceil((double) sorted.size() / numWorkers);

        List<List<Employee>> partitions = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i += chunk) {
            partitions.add(new ArrayList<>(sorted.subList(i, Math.min(i + chunk, sorted.size()))));
        }

        result.addStep(new QueryStep(1, "Range Partition",
                String.format("Range partitioned on '%s' into %d workers", partitionField, partitions.size())));

        for (int i = 0; i < partitions.size(); i++) {
            List<Employee> p = partitions.get(i);
            if (!p.isEmpty()) {
                result.addStep(new QueryStep(i + 2, "Worker " + (i + 1),
                        String.format("Worker %d: %s range [%.0f - %.0f]",
                                i + 1, partitionField,
                                getNumeric(p.get(0), partitionField),
                                getNumeric(p.get(p.size() - 1), partitionField))));
            }
        }

        // Partition pruning: nếu lọc đúng trên cột phân mảnh (điều kiện >=), bỏ qua
        // các partition có giá trị lớn nhất < filterValue (partition đã sắp xếp tăng dần)
        List<List<Employee>> activePartitions = new ArrayList<>();
        boolean canPrune = filterField.equalsIgnoreCase(partitionField);
        int pruned = 0;
        for (List<Employee> p : partitions) {
            if (canPrune && getNumeric(p.get(p.size() - 1), partitionField) < filterValue) {
                pruned++;
                result.addStep(new QueryStep(partitions.size() + 1 + pruned, "Pruned",
                        String.format("Partition [%.0f - %.0f] bị loại: không thể thỏa %s >= %.0f",
                                getNumeric(p.get(0), partitionField),
                                getNumeric(p.get(p.size() - 1), partitionField),
                                filterField, filterValue)));
            } else {
                activePartitions.add(p);
            }
        }

        ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, activePartitions.size()));
        List<Future<List<Employee>>> futures = new ArrayList<>();
        AtomicInteger totalScanned = new AtomicInteger(0);

        for (List<Employee> partition : activePartitions) {
            futures.add(executor.submit(() -> {
                List<Employee> local = new ArrayList<>();
                for (Employee e : partition) {
                    totalScanned.incrementAndGet();
                    if (getNumeric(e, filterField) >= filterValue)
                        local.add(e);
                }
                return local;
            }));
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        for (Future<List<Employee>> f : futures)
            for (Employee e : f.get())
                result.addRow(toRow(e));

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(totalScanned.get());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("""
                Range partitioning: good for range queries. Workers can be pruned if range doesn't match.
                Architecture: Simulated with Java threads.""");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Hash Partitioning ====================
    public QueryResult hashPartition(List<Employee> data, int numWorkers,
            String partitionField, String filterField, double filterValue)
            throws InterruptedException, ExecutionException {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Hash Partitioning + Parallel Selection");
        numWorkers = Math.max(1, numWorkers);
        QueryTimer timer = new QueryTimer();
        timer.start();

        List<List<Employee>> partitions = new ArrayList<>();
        for (int i = 0; i < numWorkers; i++)
            partitions.add(new ArrayList<>());
        for (Employee e : data) {
            int bucket = Math.floorMod(String.valueOf(e.getField(partitionField.toLowerCase())).hashCode(), numWorkers);
            partitions.get(bucket).add(e);
        }

        result.addStep(new QueryStep(1, "Hash Partition",
                String.format("Hash(h(%s) mod %d) → %d buckets", partitionField, numWorkers, numWorkers)));

        ExecutorService executor = Executors.newFixedThreadPool(numWorkers);
        List<Future<List<Employee>>> futures = new ArrayList<>();
        AtomicInteger totalScanned = new AtomicInteger(0);

        for (int w = 0; w < numWorkers; w++) {
            final List<Employee> partition = partitions.get(w);
            futures.add(executor.submit(() -> {
                List<Employee> local = new ArrayList<>();
                for (Employee e : partition) {
                    totalScanned.incrementAndGet();
                    if (getNumeric(e, filterField) >= filterValue)
                        local.add(e);
                }
                return local;
            }));
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
        for (Future<List<Employee>> f : futures)
            for (Employee e : f.get())
                result.addRow(toRow(e));

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(totalScanned.get());
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("""
                Hash partitioning: even distribution, good for equi-join parallelization.
                Architecture: Simulated with Java threads.""");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Sequential vs Parallel comparison ====================
    public QueryResult sequentialScan(List<Employee> data, String filterField, double filterValue) {
        QueryResult result = new QueryResult(getColumns());
        QueryMetrics metrics = new QueryMetrics();
        metrics.setAlgorithmName("Sequential Scan (baseline)");
        QueryTimer timer = new QueryTimer();
        timer.start();

        result.addStep(new QueryStep(1, "Scan", "Single-threaded sequential scan"));
        int scanned = 0;
        for (Employee e : data) {
            scanned++;
            if (getNumeric(e, filterField) >= filterValue)
                result.addRow(toRow(e));
        }

        timer.stop();
        metrics.setExecutionTimeNs(timer.getElapsedNs());
        metrics.setRecordsScanned(scanned);
        metrics.setRecordsReturned(result.getRowCount());
        metrics.setAdditionalInfo("No parallelism. Use as baseline to compare with parallel approaches.");
        result.setMetrics(metrics);
        return result;
    }

    // ==================== Helpers ====================
    private double getNumeric(Employee e, String field) {
        Object val = e.getField(field.toLowerCase());
        if (val instanceof Number)
            return ((Number) val).doubleValue();
        try {
            return Double.parseDouble(String.valueOf(val));
        } catch (Exception ex) {
            return 0;
        }
    }

    private Object[] toRow(Employee e) {
        return new Object[] { e.getEmpId(), e.getName(), e.getDepartment(),
                e.getDeptId(), String.format("%.0f", e.getSalary()), e.getAge(), e.getCity() };
    }

    private String[] getColumns() {
        return new String[] { "EmpID", "Name", "Department", "DeptID", "Salary", "Age", "City" };
    }
}