package com.queryprocessing.service;

import com.queryprocessing.algorithm.aggregate.AggregateAlgorithm;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.model.QueryResult;

// Service: Coordinates aggregate algorithm execution.

public class AggregateService {
    private final EmployeeDAO employeeDAO;
    private final AggregateAlgorithm algorithm;

    public AggregateService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
        this.algorithm = new AggregateAlgorithm();
    }

    public QueryResult runTableScanAggregate(String field, String[] functions) {
        return algorithm.tableScanAggregate(employeeDAO.findAll(), field, functions);
    }

    public QueryResult runSortBasedGrouping(String groupBy, String aggField, String[] functions) {
        return algorithm.sortBasedGrouping(employeeDAO.findAll(), groupBy, aggField, functions);
    }

    public QueryResult runHashBasedGrouping(String groupBy, String aggField, String[] functions) {
        return algorithm.hashBasedGrouping(employeeDAO.findAll(), groupBy, aggField, functions);
    }
}
