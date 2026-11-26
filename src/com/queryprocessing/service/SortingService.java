package com.queryprocessing.service;

import com.queryprocessing.algorithm.sorting.ExternalSortAlgorithm;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.model.QueryResult;

// Service: Coordinates external sorting algorithm execution.

public class SortingService {
    private final EmployeeDAO employeeDAO;

    public SortingService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public QueryResult runExternalSort(String sortField, int bufferBlocks, int blockSize) {
        ExternalSortAlgorithm algo = new ExternalSortAlgorithm(bufferBlocks, blockSize);
        return algo.externalSortMerge(employeeDAO.findAll(), sortField);
    }
}
