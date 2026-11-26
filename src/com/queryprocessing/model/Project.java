package com.queryprocessing.model;

// Model: Project entity.

public class Project {
    private int projectId;
    private String projectName;
    private int deptId;
    private String status;
    private double cost;

    public Project(int projectId, String projectName, int deptId, String status, double cost) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.deptId = deptId;
        this.status = status;
        this.cost = cost;
    }

    public int getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public int getDeptId() { return deptId; }
    public String getStatus() { return status; }
    public double getCost() { return cost; }

    public void setProjectId(int projectId) { this.projectId = projectId; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public void setDeptId(int deptId) { this.deptId = deptId; }
    public void setStatus(String status) { this.status = status; }
    public void setCost(double cost) { this.cost = cost; }

    public Object getField(String fieldName) {
        switch (fieldName.toLowerCase()) {
            case "projectid": return projectId;
            case "projectname": return projectName;
            case "deptid": return deptId;
            case "status": return status;
            case "cost": return cost;
            default: return null;
        }
    }

    @Override
    public String toString() {
        return String.format("Project{id=%d, name='%s', deptId=%d, status='%s', cost=%.0f}",
                projectId, projectName, deptId, status, cost);
    }
}
