package com.queryprocessing.dao.memory;

import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.model.Employee;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-Memory implementation of EmployeeDAO.
 * Stores data in an ArrayList. Can be replaced by JDBC implementation later.
 */
public class InMemoryEmployeeDAO implements EmployeeDAO {
    private List<Employee> employees = new ArrayList<>();

    @Override
    public List<Employee> findAll() {
        return new ArrayList<>(employees);
    }

    @Override
    public Employee findById(int empId) {
        return employees.stream()
                .filter(e -> e.getEmpId() == empId)
                .findFirst().orElse(null);
    }

    @Override
    public List<Employee> findByDeptId(int deptId) {
        return employees.stream()
                .filter(e -> e.getDeptId() == deptId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> findBySalaryRange(double min, double max) {
        return employees.stream()
                .filter(e -> e.getSalary() >= min && e.getSalary() <= max)
                .collect(Collectors.toList());
    }

    @Override
    public List<Employee> findByCity(String city) {
        return employees.stream()
                .filter(e -> e.getCity().equalsIgnoreCase(city))
                .collect(Collectors.toList());
    }

    @Override
    public void add(Employee employee) {
        employees.add(employee);
    }

    @Override
    public void update(Employee employee) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmpId() == employee.getEmpId()) {
                employees.set(i, employee);
                return;
            }
        }
    }

    @Override
    public void delete(int empId) {
        employees.removeIf(e -> e.getEmpId() == empId);
    }

    @Override
    public void clear() {
        employees.clear();
    }

    @Override
    public int count() {
        return employees.size();
    }
}
