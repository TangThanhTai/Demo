package com.queryprocessing.service;

import com.queryprocessing.algorithm.projection.ProjectionAlgorithm;
import com.queryprocessing.dao.DepartmentDAO;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.model.QueryResult;

// Service: Coordinates projection and set operations.
public class ProjectionService {
    private final EmployeeDAO employeeDAO;
    private final DepartmentDAO departmentDAO;
    private final ProjectionAlgorithm algorithm;

    public ProjectionService(EmployeeDAO employeeDAO, DepartmentDAO departmentDAO) {
        this.employeeDAO = employeeDAO;
        this.departmentDAO = departmentDAO;
        this.algorithm = new ProjectionAlgorithm();
    }

    public QueryResult runProject(String[] fields) {
        return algorithm.project(employeeDAO.findAll(), fields);
    }

    public QueryResult runEliminateDuplicatesBySort(String[] fields) {
        return algorithm.eliminateDuplicatesBySort(employeeDAO.findAll(), fields);
    }

    public QueryResult runEliminateDuplicatesByHash(String[] fields) {
        return algorithm.eliminateDuplicatesByHash(employeeDAO.findAll(), fields);
    }

    public QueryResult runUnion(String[] fields) {
        // Split employees into two halves to simulate R and S
        java.util.List<com.queryprocessing.model.Employee> all = employeeDAO.findAll();
        int mid = all.size() / 2;
        return algorithm.union(all.subList(0, mid), all.subList(mid, all.size()), fields);
    }

    public QueryResult runUnionAll(String[] fields) {
        java.util.List<com.queryprocessing.model.Employee> all = employeeDAO.findAll();
        int mid = all.size() / 2;
        return algorithm.unionAll(all.subList(0, mid), all.subList(mid, all.size()), fields);
    }

    public QueryResult runIntersect(String[] fields) {
        java.util.List<com.queryprocessing.model.Employee> all = employeeDAO.findAll();
        int third = all.size() / 3;
        // R = first 2/3, S = last 2/3 → intersection = middle third
        return algorithm.intersect(all.subList(0, third * 2), all.subList(third, all.size()), fields);
    }

    public QueryResult runSetDifference(String[] fields) {
        java.util.List<com.queryprocessing.model.Employee> all = employeeDAO.findAll();
        int mid = all.size() / 2;
        return algorithm.setDifference(all.subList(0, mid), all.subList(mid / 2, all.size()), fields);
    }

    public QueryResult runCartesianProduct() {
        return algorithm.cartesianProduct(employeeDAO.findAll(), departmentDAO.findAll());
    }
}
