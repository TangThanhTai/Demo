package com.queryprocessing.controller;

import com.queryprocessing.dao.DepartmentDAO;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.dao.ProjectDAO;
import com.queryprocessing.util.DataGenerator;

// Controller: Main application controller. Manages data generation and module controllers.

public class MainController {
    private final EmployeeDAO employeeDAO;
    private final DepartmentDAO departmentDAO;
    private final ProjectDAO projectDAO;
    private final DataGenerator dataGenerator;

    public MainController(EmployeeDAO employeeDAO, DepartmentDAO departmentDAO, ProjectDAO projectDAO) {
        this.employeeDAO = employeeDAO;
        this.departmentDAO = departmentDAO;
        this.projectDAO = projectDAO;
        this.dataGenerator = new DataGenerator(employeeDAO, departmentDAO, projectDAO);
    }

    public void generateData(int employeeCount) {
        dataGenerator.generate(employeeCount);
    }

    public int getEmployeeCount() { return employeeDAO.count(); }
    public int getDepartmentCount() { return departmentDAO.count(); }
    public int getProjectCount() { return projectDAO.count(); }

    public EmployeeDAO getEmployeeDAO() { return employeeDAO; }
    public DepartmentDAO getDepartmentDAO() { return departmentDAO; }
    public ProjectDAO getProjectDAO() { return projectDAO; }
}
