package com.queryprocessing.dao.memory;

import com.queryprocessing.dao.ProjectDAO;
import com.queryprocessing.model.Project;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-Memory implementation of ProjectDAO.
 */
public class InMemoryProjectDAO implements ProjectDAO {
    private List<Project> projects = new ArrayList<>();

    @Override
    public List<Project> findAll() { return new ArrayList<>(projects); }

    @Override
    public Project findById(int projectId) {
        return projects.stream().filter(p -> p.getProjectId() == projectId).findFirst().orElse(null);
    }

    @Override
    public List<Project> findByDeptId(int deptId) {
        return projects.stream().filter(p -> p.getDeptId() == deptId).collect(Collectors.toList());
    }

    @Override
    public List<Project> findByStatus(String status) {
        return projects.stream().filter(p -> p.getStatus().equalsIgnoreCase(status)).collect(Collectors.toList());
    }

    @Override
    public void add(Project project) { projects.add(project); }

    @Override
    public void update(Project project) {
        for (int i = 0; i < projects.size(); i++) {
            if (projects.get(i).getProjectId() == project.getProjectId()) {
                projects.set(i, project);
                return;
            }
        }
    }

    @Override
    public void delete(int projectId) { projects.removeIf(p -> p.getProjectId() == projectId); }

    @Override
    public void clear() { projects.clear(); }

    @Override
    public int count() { return projects.size(); }
}
