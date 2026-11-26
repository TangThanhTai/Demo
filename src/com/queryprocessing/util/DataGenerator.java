package com.queryprocessing.util;

import com.queryprocessing.dao.DepartmentDAO;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.dao.ProjectDAO;
import com.queryprocessing.model.Department;
import com.queryprocessing.model.Employee;
import com.queryprocessing.model.Project;
import java.util.Random;

// Utility: Generates consistent sample data for all modules.
// All data is stored in-memory via DAOs.

public class DataGenerator {
    private static final String[] FIRST_NAMES = {
        "Alice","Bob","Charlie","Diana","Edward","Fiona","George","Helen",
        "Ivan","Julia","Kevin","Linda","Michael","Nancy","Oscar","Paula",
        "Quinn","Rachel","Steve","Tina","Uma","Victor","Wendy","Xavier","Yvonne","Zack"
    };
    private static final String[] LAST_NAMES = {
        "Smith","Johnson","Williams","Brown","Jones","Garcia","Miller","Davis",
        "Wilson","Anderson","Taylor","Thomas","Jackson","White","Harris","Martin",
        "Thompson","Lee","Walker","Hall","Allen","Young","King","Wright","Scott"
    };
    private static final String[] CITIES = {
        "Hanoi","Ho Chi Minh City","Da Nang","Hue","Can Tho","Hai Phong","Nha Trang","Vung Tau"
    };
    private static final String[] PROJECT_STATUSES = {"Active","Completed","Pending","On Hold"};

    private final EmployeeDAO employeeDAO;
    private final DepartmentDAO departmentDAO;
    private final ProjectDAO projectDAO;
    private Random random;

    public DataGenerator(EmployeeDAO employeeDAO, DepartmentDAO departmentDAO, ProjectDAO projectDAO) {
        this.employeeDAO = employeeDAO;
        this.departmentDAO = departmentDAO;
        this.projectDAO = projectDAO;
        this.random = new Random(42); // Fixed seed for reproducibility
    }

    
    // Generates a full dataset with the specified number of employees.
    // Departments: 5 fixed. Projects: 8 fixed.
    
    public void generate(int employeeCount) {
        random = new Random(42);
        employeeDAO.clear();
        departmentDAO.clear();
        projectDAO.clear();

        // --- Departments (fixed 5) ---
        departmentDAO.add(new Department(1, "Engineering",   "Hanoi",           1, 500000));
        departmentDAO.add(new Department(2, "Marketing",     "Ho Chi Minh City",2, 300000));
        departmentDAO.add(new Department(3, "HR",            "Da Nang",         3, 200000));
        departmentDAO.add(new Department(4, "Finance",       "Hanoi",           4, 400000));
        departmentDAO.add(new Department(5, "Operations",    "Hai Phong",       5, 350000));

        // --- Projects (fixed 8) ---
        projectDAO.add(new Project(1, "Alpha System",   1, "Active",    120000));
        projectDAO.add(new Project(2, "Beta Platform",  2, "Active",    85000));
        projectDAO.add(new Project(3, "Gamma Portal",   3, "Completed", 60000));
        projectDAO.add(new Project(4, "Delta Analytics",1, "Active",    200000));
        projectDAO.add(new Project(5, "Epsilon CRM",    2, "Pending",   95000));
        projectDAO.add(new Project(6, "Zeta Finance",   4, "Active",    150000));
        projectDAO.add(new Project(7, "Eta Logistics",  5, "On Hold",   75000));
        projectDAO.add(new Project(8, "Theta HR Tool",  3, "Active",    45000));

        // --- Employees ---
        int[] deptIds = {1, 2, 3, 4, 5};
        int[] projectIds = {1, 2, 3, 4, 5, 6, 7, 8};

        for (int i = 1; i <= employeeCount; i++) {
            String name = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)] + " " +
                          LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            int deptId = deptIds[random.nextInt(deptIds.length)];
            String deptName = getDeptName(deptId);
            double salary = 30000 + random.nextInt(70000);
            int age = 22 + random.nextInt(43);
            String city = CITIES[random.nextInt(CITIES.length)];
            int projectId = projectIds[random.nextInt(projectIds.length)];

            employeeDAO.add(new Employee(i, name, deptName, deptId, salary, age, city, projectId));
        }
    }

    private String getDeptName(int deptId) {
        switch (deptId) {
            case 1: return "Engineering";
            case 2: return "Marketing";
            case 3: return "HR";
            case 4: return "Finance";
            case 5: return "Operations";
            default: return "Unknown";
        }
    }

    public static String randomName(Random rnd) {
        String[] fn = {"Alice","Bob","Charlie","Diana","Edward","Fiona","George","Helen"};
        String[] ln = {"Smith","Johnson","Williams","Brown","Jones","Garcia","Miller","Davis"};
        return fn[rnd.nextInt(fn.length)] + " " + ln[rnd.nextInt(ln.length)];
    }
}
