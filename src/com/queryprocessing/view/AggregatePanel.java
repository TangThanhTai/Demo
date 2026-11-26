package com.queryprocessing.view;

import com.queryprocessing.controller.AggregateController;
import com.queryprocessing.model.QueryResult;
import java.awt.*;
import javax.swing.*;

// View: Aggregate operations panel (Chapter 18.6).
// Results are shown in a separate (modeless) dialog window.

public class AggregatePanel extends JPanel {
    private AggregateController controller;
    private ResultPanel resultPanel;
    private JDialog resultDialog;

    private JComboBox<String> methodBox;
    private JComboBox<String> fieldBox;
    private JComboBox<String> groupByBox;
    private JCheckBox minCheck, maxCheck, countCheck, sumCheck, avgCheck;
    private JButton runBtn, resetBtn;
    private JTextArea explanationArea;

    public AggregatePanel(AggregateController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Module 6: Aggregate Operations (Chapter 18.6)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(new Color(30, 100, 180));
        add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(BorderFactory.createTitledBorder("Aggregate Configuration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        String[] methods = {"Table Scan", "Sort-Based Grouping", "Hash-Based Grouping"};
        methodBox = new JComboBox<>(methods);
        addRow(controls, "Method:", methodBox, gbc);

        String[] numFields = {"salary", "age", "empid", "deptid", "projectid"};
        fieldBox = new JComboBox<>(numFields);
        addRow(controls, "Aggregate Field:", fieldBox, gbc);

        String[] groupFields = {"(none)", "department", "city", "deptid"};
        groupByBox = new JComboBox<>(groupFields);
        groupByBox.setSelectedItem("department");
        addRow(controls, "GROUP BY:", groupByBox, gbc);

        // Function checkboxes
        gbc.gridx = 0; gbc.gridwidth = 2;
        controls.add(new JLabel("Functions:"), gbc); gbc.gridy++;
        gbc.gridwidth = 1;
        minCheck = new JCheckBox("MIN", false); maxCheck = new JCheckBox("MAX", false);
        countCheck = new JCheckBox("COUNT", true); sumCheck = new JCheckBox("SUM", true);
        avgCheck = new JCheckBox("AVG", true);
        controls.add(minCheck, gbc); gbc.gridx = 1;
        controls.add(maxCheck, gbc); gbc.gridy++; gbc.gridx = 0;
        controls.add(countCheck, gbc); gbc.gridx = 1;
        controls.add(sumCheck, gbc); gbc.gridy++; gbc.gridx = 0;
        controls.add(avgCheck, gbc); gbc.gridy++;

        JPanel btnPanel = new JPanel(new FlowLayout());
        runBtn = new JButton("▶ Run");
        runBtn.setOpaque(true);
        runBtn.setRolloverEnabled(false);
        runBtn.setContentAreaFilled(true);
        runBtn.setBorderPainted(false);
        runBtn.setBackground(new Color(70, 130, 180));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFocusPainted(false);
        resetBtn = new JButton("↺ Reset");
        resetBtn.setFocusPainted(false);
        btnPanel.add(runBtn); btnPanel.add(resetBtn);
        gbc.gridwidth = 2;
        controls.add(btnPanel, gbc); gbc.gridy++;

        explanationArea = new JTextArea();
        explanationArea.setEditable(false);
        explanationArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setBackground(new Color(245, 250, 255));
        JScrollPane expScroll = new JScrollPane(explanationArea);
        expScroll.setBorder(BorderFactory.createTitledBorder("Explanation"));

        // Left: configuration + buttons. Right: explanation text area.
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(controls, BorderLayout.NORTH);
        leftPanel.setPreferredSize(new Dimension(450, 0));
        add(leftPanel, BorderLayout.WEST);
        add(expScroll, BorderLayout.CENTER);

        // Result panel is hosted in a separate dialog (created on first use)
        resultPanel = new ResultPanel();

        methodBox.addActionListener(e -> updateExplanation());
        runBtn.addActionListener(e -> run());
        resetBtn.addActionListener(e -> reset());
        updateExplanation();
    }

    private void addRow(JPanel p, String label, JComponent comp, GridBagConstraints gbc) {
        gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(comp, gbc);
        gbc.gridy++;
    }

    // Shows the result in a separate modeless window (created once, reused). 
    private void showResultDialog() {
        if (resultDialog == null) {
            Window owner = SwingUtilities.getWindowAncestor(this);
            resultDialog = new JDialog(owner, "Aggregate Result", Dialog.ModalityType.MODELESS);
            resultDialog.setLayout(new BorderLayout());
            resultDialog.add(resultPanel, BorderLayout.CENTER);
            resultDialog.setSize(900, 500);
            resultDialog.setLocationRelativeTo(this);
            resultDialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        }
        if (!resultDialog.isVisible()) resultDialog.setVisible(true);
        resultDialog.toFront();
    }

    private String[] getSelectedFunctions() {
        java.util.List<String> fns = new java.util.ArrayList<>();
        if (minCheck.isSelected())   fns.add("MIN");
        if (maxCheck.isSelected())   fns.add("MAX");
        if (countCheck.isSelected()) fns.add("COUNT");
        if (sumCheck.isSelected())   fns.add("SUM");
        if (avgCheck.isSelected())   fns.add("AVG");
        if (fns.isEmpty()) fns.add("COUNT");
        return fns.toArray(new String[0]);
    }

    private void run() {
        String method = (String) methodBox.getSelectedItem();
        String field = (String) fieldBox.getSelectedItem();
        String groupBy = (String) groupByBox.getSelectedItem();
        String[] fns = getSelectedFunctions();

        showResultDialog();
        resultPanel.setStatus("Running " + method + "...");

        SwingWorker<QueryResult, Void> worker = new SwingWorker<>() {
            @Override protected QueryResult doInBackground() {
                if ("Table Scan".equals(method) || "(none)".equals(groupBy)) {
                    return controller.runTableScan(field, fns);
                } else if ("Sort-Based Grouping".equals(method)) {
                    return controller.runSortGrouping(groupBy, field, fns);
                } else {
                    return controller.runHashGrouping(groupBy, field, fns);
                }
            }
            @Override protected void done() {
                try {
                    QueryResult res = get();
                    if (res != null) resultPanel.displayResult(res);
                    else resultPanel.setError("Aggregate failed.");
                } catch (Exception ex) { resultPanel.setError(ex.getMessage()); }
            }
        };
        worker.execute();
    }

    private void reset() {
        methodBox.setSelectedIndex(0);
        fieldBox.setSelectedItem("salary");
        groupByBox.setSelectedItem("department");
        countCheck.setSelected(true); sumCheck.setSelected(true); avgCheck.setSelected(true);
        minCheck.setSelected(false); maxCheck.setSelected(false);
        resultPanel.clear();
        if (resultDialog != null) resultDialog.setVisible(false);
        updateExplanation();
    }

    private void updateExplanation() {
        String method = (String) methodBox.getSelectedItem();
        switch (method) {
            case "Table Scan":
                explanationArea.setText("Table Scan Aggregate:\n" +
                    "- Scans entire table once.\n- Maintains running MIN/MAX/SUM/COUNT.\n" +
                    "- Cost: b block accesses.\n- Simple but cannot use GROUP BY optimally.\n" +
                    "- Good for small tables or when no index exists.");
                break;
            case "Sort-Based Grouping":
                explanationArea.setText("Sort-Based Grouping:\n" +
                    "1. Sort records on GROUP BY attribute.\n" +
                    "2. Single scan: aggregate within consecutive groups.\n\n" +
                    "Cost: sort cost + b block accesses.\n\n" +
                    "Advantage: output is in sorted order.\n" +
                    "Best when sorting is already needed elsewhere.");
                break;
            case "Hash-Based Grouping":
                explanationArea.setText("Hash-Based Grouping:\n" +
                    "1. Hash records into buckets by GROUP BY key.\n" +
                    "2. Aggregate within each bucket.\n\n" +
                    "Cost: O(n) average.\n\n" +
                    "Advantage: no sorting needed, faster on average.\n" +
                    "Best when hash table fits in memory.");
                break;
        }
    }
}