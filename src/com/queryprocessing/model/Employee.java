package com.queryprocessing.model;


// Model: Employee entity representing a database record.
// Used across all query processing modules for demonstration.

public class Employee {
    private int empId;
    private String name;
    private String department;
    private int deptId;
    private double salary;
    private int age;
    private String city;
    private int projectId;

    public Employee(int empId, String name, String department, int deptId,
                    double salary, int age, String city, int projectId) {
        this.empId = empId;
        this.name = name;
        this.department = department;
        this.deptId = deptId;
        this.salary = salary;
        this.age = age;
        this.city = city;
        this.projectId = projectId;
    }

    public int getEmpId() { return empId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public int getDeptId() { return deptId; }
    public double getSalary() { return salary; }
    public int getAge() { return age; }
    public String getCity() { return city; }
    public int getProjectId() { return projectId; }

    public void setEmpId(int empId) { this.empId = empId; }
    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setDeptId(int deptId) { this.deptId = deptId; }
    public void setSalary(double salary) { this.salary = salary; }
    public void setAge(int age) { this.age = age; }
    public void setCity(String city) { this.city = city; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public Object getField(String fieldName) {
        switch (fieldName.toLowerCase()) {
            case "empid": return empId;
            case "name": return name;
            case "department": return department;
            case "deptid": return deptId;
            case "salary": return salary;
            case "age": return age;
            case "city": return city;
            case "projectid": return projectId;
            default: return null;
        }
    }

    @Override
    public String toString() {
        return String.format("Employee{id=%d, name='%s', dept='%s', salary=%.0f, age=%d, city='%s'}",
                empId, name, department, salary, age, city);
    }

    public Employee copy() {
        return new Employee(empId, name, department, deptId, salary, age, city, projectId);
    }
}
