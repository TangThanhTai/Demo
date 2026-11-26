package com.queryprocessing.dao.memory;

import com.queryprocessing.dao.DepartmentDAO;
import com.queryprocessing.model.Department;
import java.util.ArrayList;
import java.util.List;

/**
 * In-Memory implementation of DepartmentDAO.
 */
public class InMemoryDepartmentDAO implements DepartmentDAO {
    private List<Department> departments = new ArrayList<>();

    @Override
    public List<Department> findAll() { return new ArrayList<>(departments); }

    @Override
    public Department findById(int deptId) {
        return departments.stream().filter(d -> d.getDeptId() == deptId).findFirst().orElse(null);
    }

    @Override
    public Department findByName(String name) {
        return departments.stream().filter(d -> d.getDeptName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @Override
    public void add(Department department) { departments.add(department); }

    @Override
    public void update(Department department) {
        for (int i = 0; i < departments.size(); i++) {
            if (departments.get(i).getDeptId() == department.getDeptId()) {
                departments.set(i, department);
                return;
            }
        }
    }

    @Override
    public void delete(int deptId) { departments.removeIf(d -> d.getDeptId() == deptId); }

    @Override
    public void clear() { departments.clear(); }

    @Override
    public int count() { return departments.size(); }
}
