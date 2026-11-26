package com.queryprocessing.dao;

import com.queryprocessing.model.Employee;
import java.util.List;

// DAO Interface: Employee data access.
// Designed for future SQL Server implementation.

public interface EmployeeDAO {
    List<Employee> findAll();
    Employee findById(int empId);
    List<Employee> findByDeptId(int deptId);
    List<Employee> findBySalaryRange(double min, double max);
    List<Employee> findByCity(String city);
    void add(Employee employee);
    void update(Employee employee);
    void delete(int empId);
    void clear();
    int count();
}
