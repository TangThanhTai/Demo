package com.queryprocessing.dao;

import com.queryprocessing.model.Project;
import java.util.List;

// DAO Interface: Project data access.

public interface ProjectDAO {
    List<Project> findAll();
    Project findById(int projectId);
    List<Project> findByDeptId(int deptId);
    List<Project> findByStatus(String status);
    void add(Project project);
    void update(Project project);
    void delete(int projectId);
    void clear();
    int count();
}
