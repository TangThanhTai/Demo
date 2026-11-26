package com.queryprocessing.model;

// Model: Department entity.

public class Department {
    private int deptId;
    private String deptName;
    private String location;
    private int managerId;
    private double budget;

    public Department(int deptId, String deptName, String location, int managerId, double budget) {
        this.deptId = deptId;
        this.deptName = deptName;
        this.location = location;
        this.managerId = managerId;
        this.budget = budget;
    }

    public int getDeptId() { return deptId; }
    public String getDeptName() { return deptName; }
    public String getLocation() { return location; }
    public int getManagerId() { return managerId; }
    public double getBudget() { return budget; }

    public void setDeptId(int deptId) { this.deptId = deptId; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public void setLocation(String location) { this.location = location; }
    public void setManagerId(int managerId) { this.managerId = managerId; }
    public void setBudget(double budget) { this.budget = budget; }

    public Object getField(String fieldName) {
        switch (fieldName.toLowerCase()) {
            case "deptid": return deptId;
            case "deptname": return deptName;
            case "location": return location;
            case "managerid": return managerId;
            case "budget": return budget;
            default: return null;
        }
    }

    @Override
    public String toString() {
        return String.format("Department{id=%d, name='%s', location='%s', budget=%.0f}",
                deptId, deptName, location, budget);
    }
}
