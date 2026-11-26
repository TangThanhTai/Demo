package com.queryprocessing;

import com.queryprocessing.controller.MainController;
import com.queryprocessing.dao.DepartmentDAO;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.dao.ProjectDAO;
import com.queryprocessing.dao.memory.InMemoryDepartmentDAO;
import com.queryprocessing.dao.memory.InMemoryEmployeeDAO;
import com.queryprocessing.dao.memory.InMemoryProjectDAO;
import com.queryprocessing.view.MainFrame;
import javax.swing.*;

/**
 * Main: Entry point for the Query Processing Demo application.
 * Chapter 18 – Strategies for Query Processing
 * Fundamentals of Database Systems, 7th Edition
 *
 * Run: java -cp out com.queryprocessing.Main
 */
public class Main {
    public static void main(String[] args) {
        // Set system Look & Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default Swing LAF
        }

        // Initialize DAOs (in-memory)
        EmployeeDAO employeeDAO = new InMemoryEmployeeDAO();
        DepartmentDAO departmentDAO = new InMemoryDepartmentDAO();
        ProjectDAO projectDAO = new InMemoryProjectDAO();

        // Initialize main controller
        MainController mainController = new MainController(employeeDAO, departmentDAO, projectDAO);

        // Generate default sample data (100 employees)
        mainController.generateData(1000);

        // Launch GUI on EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(mainController);
            frame.setVisible(true);
        });
    }
}
