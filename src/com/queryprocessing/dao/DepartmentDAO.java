package com.queryprocessing.dao;

import com.queryprocessing.model.Department;
import java.util.List;

// DAO Interface: Department data access.
public interface DepartmentDAO {
    List<Department> findAll();
    Department findById(int deptId);
    Department findByName(String name);
    void add(Department department);
    void update(Department department);
    void delete(int deptId);
    void clear();
    int count();
}
