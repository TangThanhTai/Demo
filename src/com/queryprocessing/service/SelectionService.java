package com.queryprocessing.service;

import com.queryprocessing.algorithm.selection.SelectionAlgorithm;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.model.Employee;
import com.queryprocessing.model.QueryResult;
import java.util.List;

// Service: Coordinates selection algorithm execution.

public class SelectionService {
    private final EmployeeDAO employeeDAO;
    private final SelectionAlgorithm algorithm;

    public SelectionService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
        this.algorithm = new SelectionAlgorithm();
    }

    public QueryResult runLinearSearch(String field, String operator, String value) {
        return algorithm.linearSearch(employeeDAO.findAll(), field, operator, value);
    }

    public QueryResult runBinarySearch(String field, String value) {
        return algorithm.binarySearch(employeeDAO.findAll(), field, value);
    }

    public QueryResult runPrimaryIndexSearch(int targetId) {
        return algorithm.primaryIndexSearch(employeeDAO.findAll(), targetId);
    }

    public QueryResult runClusteringIndexSearch(String field, String value) {
        return algorithm.clusteringIndexSearch(employeeDAO.findAll(), field, value);
    }

    public QueryResult runBPlusTreeSearch(String field, String value) {
        return algorithm.bPlusTreeSearch(employeeDAO.findAll(), field, value);
    }

    public QueryResult runBitmapIndexSearch(String field, String value) {
        return algorithm.bitmapIndexSearch(employeeDAO.findAll(), field, value);
    }

    public QueryResult runConjunctiveSearch(String f1, String v1, String f2, String v2) {
        return algorithm.conjunctiveSearch(employeeDAO.findAll(), f1, v1, f2, v2);
    }

    public QueryResult runDisjunctiveSearch(String f1, String v1, String f2, String v2) {
        return algorithm.disjunctiveSearch(employeeDAO.findAll(), f1, v1, f2, v2);
    }

    public List<Employee> getAllEmployees() {
        return employeeDAO.findAll();
    }
}
