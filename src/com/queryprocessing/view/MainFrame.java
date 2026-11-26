package com.queryprocessing.view;

import com.queryprocessing.controller.*;
import com.queryprocessing.dao.DepartmentDAO;
import com.queryprocessing.dao.EmployeeDAO;
import com.queryprocessing.dao.ProjectDAO;
import com.queryprocessing.model.Department;
import com.queryprocessing.model.Employee;
import com.queryprocessing.model.Project;
import com.queryprocessing.service.*;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


// View: Main application window.
// Uses JTabbedPane to host all 8 modules.

public class MainFrame extends JFrame {
    private final MainController mainController;
    private JTabbedPane tabbedPane;
    private JLabel statusBar;
    private JSpinner recordCountSpinner;

    public MainFrame(MainController mainController) {
        this.mainController = mainController;
        setTitle("Chapter 18 – Strategies for Query Processing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        enlargeDefaultFonts(14f);
        setSize(1150, 750);
        setMinimumSize(new Dimension(750, 600));
        setLocationRelativeTo(null);
        buildUI();
    }

    // Raise every Swing default font to at least {@code minSize} so labels,
    // buttons, tabs, etc. are readable.
    
    private static void enlargeDefaultFonts(float minSize) {
        java.util.List<Object> keys = java.util.Collections.list(UIManager.getDefaults().keys());
        for (Object key : keys) {
            if (key instanceof String s && s.endsWith(".font")) {
                Font f = UIManager.getFont(key);
                if (f != null && f.getSize2D() < minSize) {
                    UIManager.put(key, new javax.swing.plaf.FontUIResource(f.deriveFont(minSize)));
                }
            }
        }
    }

    // Make a popup table comfortable to read. 
    private static void styleTable(JTable table) {
        table.setFont(table.getFont().deriveFont(14f));
        table.setRowHeight(28);
        ResultPanel.styleHeader(table);
    }

    private void buildUI() {
        // ---- Menu Bar ----
        JMenuBar menuBar = new JMenuBar();
        JMenu dataMenu = new JMenu("Data");
        JMenuItem genItem = new JMenuItem("Generate Sample Data");
        JMenuItem viewEmpItem = new JMenuItem("View Employees");
        JMenuItem viewDeptItem = new JMenuItem("View Departments");
        JMenuItem viewProjItem = new JMenuItem("View Projects");
        dataMenu.add(genItem);
        dataMenu.addSeparator();
        dataMenu.add(viewEmpItem);
        dataMenu.add(viewDeptItem);
        dataMenu.add(viewProjItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        helpMenu.add(aboutItem);

        menuBar.add(dataMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // ---- Main Layout ----
        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // ---- Top toolbar ----
        JPanel toolbar = buildToolbar();
        mainPanel.add(toolbar, BorderLayout.NORTH);

        // ---- Tabbed Pane ----
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(tabbedPane.getFont().deriveFont(Font.BOLD, 15f));

        // Wire up controllers and panels
        EmployeeDAO eDao = mainController.getEmployeeDAO();
        DepartmentDAO dDao = mainController.getDepartmentDAO();
        ProjectDAO pDao = mainController.getProjectDAO();

        // Module 1: Dashboard
        tabbedPane.addTab("📋 Overview", new DashboardPanel());

        // Module 2: Sorting
        SortingService sortSvc = new SortingService(eDao);
        SortingController sortCtrl = new SortingController(sortSvc);
        tabbedPane.addTab("🔢 External Sort", new SortingPanel(sortCtrl));

        // Module 3: Selection
        SelectionService selSvc = new SelectionService(eDao);
        SelectionController selCtrl = new SelectionController(selSvc);
        tabbedPane.addTab("🔍 Selection", new SelectionPanel(selCtrl));

        // Module 4: Join
        JoinService joinSvc = new JoinService(eDao, dDao);
        JoinController joinCtrl = new JoinController(joinSvc);
        tabbedPane.addTab("🔗 Join", new JoinPanel(joinCtrl));

        // Module 5: Projection
        ProjectionService projSvc = new ProjectionService(eDao, dDao);
        ProjectionController projCtrl = new ProjectionController(projSvc);
        tabbedPane.addTab("📐 Projection & Sets", new ProjectionPanel(projCtrl));

        // Module 6: Aggregate
        AggregateService aggSvc = new AggregateService(eDao);
        AggregateController aggCtrl = new AggregateController(aggSvc);
        tabbedPane.addTab("∑ Aggregate", new AggregatePanel(aggCtrl));

        // Module 7: Pipeline
        PipelineService pipeSvc = new PipelineService(eDao);
        PipelineController pipeCtrl = new PipelineController(pipeSvc);
        tabbedPane.addTab("⚡ Pipeline", new PipelinePanel(pipeCtrl));

        // Module 8: Parallel
        ParallelProcessingService paraSvc = new ParallelProcessingService(eDao);
        ParallelController paraCtrl = new ParallelController(paraSvc);
        tabbedPane.addTab("⊞ Parallel", new ParallelPanel(paraCtrl));

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // ---- Status Bar ----
        statusBar = new JLabel("  Ready. Data loaded: " + mainController.getEmployeeCount()
                + " employees, " + mainController.getDepartmentCount()
                + " departments, " + mainController.getProjectCount() + " projects.");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setFont(statusBar.getFont().deriveFont(12f));
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);

        // ---- Wire menu actions ----
        genItem.addActionListener(e -> generateData());
        viewEmpItem.addActionListener(e -> showTableData("Employees",
                new String[] { "EmpID", "Name", "Department", "DeptID", "Salary", "Age", "City", "ProjectID" },
                mainController.getEmployeeDAO().findAll()));
        viewDeptItem.addActionListener(e -> showDeptData());
        viewProjItem.addActionListener(e -> showProjData());
        aboutItem.addActionListener(e -> showAbout());
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        toolbar.setBorder(BorderFactory.createEtchedBorder());
        toolbar.setBackground(new Color(240, 245, 255));

        toolbar.add(new JLabel("Records:"));
        recordCountSpinner = new JSpinner(new SpinnerNumberModel(100, 20, 10000, 50));
        recordCountSpinner.setPreferredSize(new Dimension(110, 32));
        toolbar.add(recordCountSpinner);

        JButton genBtn = new JButton("⟳ Generate Data");
        genBtn.setBackground(new Color(60, 150, 60));
        genBtn.setOpaque(true);
        genBtn.setRolloverEnabled(false);
        genBtn.setContentAreaFilled(true);
        genBtn.setBorderPainted(false);
        genBtn.setForeground(Color.WHITE);
        genBtn.setFocusPainted(false);
        genBtn.setFont(genBtn.getFont().deriveFont(Font.BOLD));
        genBtn.addActionListener(e -> generateData());
        toolbar.add(genBtn);

        toolbar.add(new JSeparator(JSeparator.VERTICAL));
        toolbar.add(new JLabel("Chapter 18 – Strategies for Query Processing"));

        return toolbar;
    }

    private void generateData() {
        int count = (int) recordCountSpinner.getValue();
        mainController.generateData(count);
        updateStatus();
        JOptionPane.showMessageDialog(this,
                String.format("Generated:\n  %d Employees\n  %d Departments\n  %d Projects",
                        mainController.getEmployeeCount(),
                        mainController.getDepartmentCount(),
                        mainController.getProjectCount()),
                "Data Generated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateStatus() {
        statusBar.setText("  Data loaded: " + mainController.getEmployeeCount()
                + " employees, " + mainController.getDepartmentCount()
                + " departments, " + mainController.getProjectCount() + " projects.");
    }

    private void showTableData(String title, String[] cols, List<Employee> employees) {
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Employee e : employees) {
            model.addRow(new Object[] { e.getEmpId(), e.getName(), e.getDepartment(),
                    e.getDeptId(), String.format("%.0f", e.getSalary()),
                    e.getAge(), e.getCity(), e.getProjectId() });
        }
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(1100, 600));
        JOptionPane.showMessageDialog(this, scroll, title + " (" + employees.size() + " records)",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void showDeptData() {
        String[] cols = { "DeptID", "DeptName", "Location", "ManagerID", "Budget" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Department d : mainController.getDepartmentDAO().findAll()) {
            model.addRow(new Object[] { d.getDeptId(), d.getDeptName(), d.getLocation(),
                    d.getManagerId(), String.format("%.0f", d.getBudget()) });
        }
        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(800, 260));
        JOptionPane.showMessageDialog(this, scroll, "Departments", JOptionPane.PLAIN_MESSAGE);
    }

    private void showProjData() {
        String[] cols = { "ProjectID", "ProjectName", "DeptID", "Status", "Cost" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Project p : mainController.getProjectDAO().findAll()) {
            model.addRow(new Object[] { p.getProjectId(), p.getProjectName(), p.getDeptId(),
                    p.getStatus(), String.format("%.0f", p.getCost()) });
        }
        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(800, 380));
        JOptionPane.showMessageDialog(this, scroll, "Projects", JOptionPane.PLAIN_MESSAGE);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "<html><b>Chapter 18 – Strategies for Query Processing</b><br><br>" +
                        "Fundamentals of Database Systems, 7th Edition<br><br>" +
                        "Modules:<br>" +
                        "• Overview: Query Processing Pipeline<br>" +
                        "• External Sort-Merge Algorithm<br>" +
                        "• Selection Algorithms (S1–S7, Conjunctive, Disjunctive)<br>" +
                        "• Join Algorithms (J1–J5)<br>" +
                        "• Projection & Set Operations<br>" +
                        "• Aggregate Operations<br>" +
                        "• Pipelining vs Materialization (Iterator Model)<br>" +
                        "• Parallel Query Processing<br><br>" +
                        "Built with Java SE 17 + Swing. No JDBC, No SQL Server, No Maven.<br><br>" +
                        "<i>All data is in-memory. Architecture: MVC + DAO.</i></html>",
                "About", JOptionPane.INFORMATION_MESSAGE);
    }
}