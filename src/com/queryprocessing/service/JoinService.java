package com.queryprocessing.service;

import com.queryprocessing.algorithm.join.JoinAlgorithm;
import com.queryprocessing.dao.DepartmentDAO;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.model.QueryResult;

// Service: Coordinates join algorithm execution.

public class JoinService {
    private final EmployeeDAO employeeDAO;
    private final DepartmentDAO departmentDAO;
    private final JoinAlgorithm algorithm;

    public JoinService(EmployeeDAO employeeDAO, DepartmentDAO departmentDAO) {
        this.employeeDAO = employeeDAO;
        this.departmentDAO = departmentDAO;
        this.algorithm = new JoinAlgorithm();
    }

    public QueryResult runNestedLoopJoin(String joinType) {
        return algorithm.nestedLoopJoin(employeeDAO.findAll(), departmentDAO.findAll(), joinType);
    }

    public QueryResult runIndexBasedNLJoin() {
        return algorithm.indexBasedNLJoin(employeeDAO.findAll(), departmentDAO.findAll());
    }

    public QueryResult runSortMergeJoin() {
        return algorithm.sortMergeJoin(employeeDAO.findAll(), departmentDAO.findAll());
    }

    public QueryResult runHashJoin() {
        return algorithm.hashJoin(employeeDAO.findAll(), departmentDAO.findAll());
    }

    public QueryResult runHybridHashJoin() {
        return algorithm.hybridHashJoin(employeeDAO.findAll(), departmentDAO.findAll());
    }
}
