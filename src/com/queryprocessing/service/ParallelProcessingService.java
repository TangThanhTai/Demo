package com.queryprocessing.service;

import com.queryprocessing.algorithm.parallel.ParallelAlgorithm;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.model.QueryResult;
import java.util.concurrent.ExecutionException;

// Service: Coordinates parallel query processing demonstrations.

public class ParallelProcessingService {
    private final EmployeeDAO employeeDAO;
    private final ParallelAlgorithm algorithm;

    public ParallelProcessingService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
        this.algorithm = new ParallelAlgorithm();
    }

    public QueryResult runRoundRobin(int workers, String filterField, double filterValue)
            throws InterruptedException, ExecutionException {
        return algorithm.roundRobinPartition(employeeDAO.findAll(), workers, filterField, filterValue);
    }

    public QueryResult runRangePartition(int workers, String partField, String filterField, double filterValue)
            throws InterruptedException, ExecutionException {
        return algorithm.rangePartition(employeeDAO.findAll(), workers, partField, filterField, filterValue);
    }

    public QueryResult runHashPartition(int workers, String partField, String filterField, double filterValue)
            throws InterruptedException, ExecutionException {
        return algorithm.hashPartition(employeeDAO.findAll(), workers, partField, filterField, filterValue);
    }

    public QueryResult runSequential(String filterField, double filterValue) {
        return algorithm.sequentialScan(employeeDAO.findAll(), filterField, filterValue);
    }
}
