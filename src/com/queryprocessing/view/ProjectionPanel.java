package com.queryprocessing.view;

import com.queryprocessing.controller.ProjectionController;
import com.queryprocessing.model.QueryResult;
import java.awt.*;
import javax.swing.*;


// View: Projection and Set Operations panel (Chapter 18.5).
// Results are shown in a separate (modeless) dialog window.

public class ProjectionPanel extends JPanel {
    private ProjectionController controller;
    private ResultPanel resultPanel;
    private JDialog resultDialog;

    private JComboBox<String> operationBox;
    private JCheckBox[] fieldChecks;
    private JButton runBtn, resetBtn;
    private JTextArea explanationArea;

    private static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("SansSerif", Font.PLAIN, 14);

    private static final String[] ALL_FIELDS = {"empid", "name", "department", "deptid", "salary", "age", "city"};

    public ProjectionPanel(ProjectionController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Module 5: Projection & Set Operations (Chapter 18.5)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(30, 100, 180));
        add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(BorderFactory.createTitledBorder("Configuration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;

        // ---- Operation (label above, full-width combo) ----
        String[] ops = {"Projection", "Dedup by Sort", "Dedup by Hash",
                "UNION", "UNION ALL", "INTERSECT", "SET DIFFERENCE", "CARTESIAN PRODUCT"};
        operationBox = new JComboBox<>(ops);
        operationBox.setFont(FIELD_FONT);
        operationBox.setPreferredSize(new Dimension(0, 34));

        JLabel opLabel = new JLabel("Operation:");
        opLabel.setFont(LABEL_FONT);
        gbc.insets = new Insets(8, 10, 0, 10);
        controls.add(opLabel, gbc); gbc.gridy++;
        gbc.insets = new Insets(2, 10, 8, 10);
        controls.add(operationBox, gbc); gbc.gridy++;

        // ---- Field checkboxes (2 columns, evenly spaced) ----
        JLabel fieldsLabel = new JLabel("Select Fields (for Projection/Dedup):");
        fieldsLabel.setFont(LABEL_FONT);
        gbc.insets = new Insets(6, 10, 2, 10);
        controls.add(fieldsLabel, gbc); gbc.gridy++;

        JPanel checkPanel = new JPanel(new GridLayout(0, 2, 10, 6));
        fieldChecks = new JCheckBox[ALL_FIELDS.length];
        for (int i = 0; i < ALL_FIELDS.length; i++) {
            fieldChecks[i] = new JCheckBox(ALL_FIELDS[i], i < 3);
            fieldChecks[i].setFont(FIELD_FONT);
            fieldChecks[i].setFocusPainted(false);
            checkPanel.add(fieldChecks[i]);
        }
        gbc.insets = new Insets(2, 10, 8, 10);
        controls.add(checkPanel, gbc); gbc.gridy++;

        // ---- Buttons ----
        runBtn = new JButton("▶  Run");
        runBtn.setOpaque(true);
        runBtn.setRolloverEnabled(false);
        runBtn.setContentAreaFilled(true);
        runBtn.setBorderPainted(false);
        runBtn.setBackground(new Color(70, 130, 180));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFocusPainted(false);
        resetBtn = new JButton("↺  Reset");
        resetBtn.setFocusPainted(false);
        for (JButton b : new JButton[] {runBtn, resetBtn}) {
            b.setFont(new Font("SansSerif", Font.BOLD, 14));
            b.setPreferredSize(new Dimension(0, 40));
        }
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.add(runBtn);
        btnPanel.add(resetBtn);
        gbc.insets = new Insets(6, 10, 8, 10);
        controls.add(btnPanel, gbc); gbc.gridy++;

        // ---- Explanation ----
        explanationArea = new JTextArea();
        explanationArea.setEditable(false);
        explanationArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setMargin(new Insets(8, 10, 8, 10));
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

        operationBox.addActionListener(e -> updateExplanation());
        runBtn.addActionListener(e -> run());
        resetBtn.addActionListener(e -> reset());
        updateExplanation();
    }

    // Shows the result in a separate modeless window (created once, reused).
    private void showResultDialog() {
        if (resultDialog == null) {
            Window owner = SwingUtilities.getWindowAncestor(this);
            resultDialog = new JDialog(owner, "Projection / Set Operation Result", Dialog.ModalityType.MODELESS);
            resultDialog.setLayout(new BorderLayout());
            resultDialog.add(resultPanel, BorderLayout.CENTER);
            resultDialog.setSize(900, 500);
            resultDialog.setLocationRelativeTo(this);
            resultDialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        }
        if (!resultDialog.isVisible()) resultDialog.setVisible(true);
        resultDialog.toFront();
    }

    private String[] getSelectedFields() {
        java.util.List<String> selected = new java.util.ArrayList<>();
        for (int i = 0; i < ALL_FIELDS.length; i++) {
            if (fieldChecks[i].isSelected()) selected.add(ALL_FIELDS[i]);
        }
        if (selected.isEmpty()) selected.add("name");
        return selected.toArray(new String[0]);
    }

    private void run() {
        String op = (String) operationBox.getSelectedItem();
        String[] fields = getSelectedFields();

        showResultDialog();
        resultPanel.setStatus("Running " + op + "...");

        SwingWorker<QueryResult, Void> worker = new SwingWorker<>() {
            @Override protected QueryResult doInBackground() {
                switch (op) {
                    case "Projection":        return controller.runProject(fields);
                    case "Dedup by Sort":     return controller.runDedupBySort(fields);
                    case "Dedup by Hash":     return controller.runDedupByHash(fields);
                    case "UNION":             return controller.runUnion(fields);
                    case "UNION ALL":         return controller.runUnionAll(fields);
                    case "INTERSECT":         return controller.runIntersect(fields);
                    case "SET DIFFERENCE":    return controller.runSetDifference(fields);
                    case "CARTESIAN PRODUCT": return controller.runCartesianProduct();
                    default: return controller.runProject(fields);
                }
            }
            @Override protected void done() {
                try {
                    QueryResult res = get();
                    if (res != null) resultPanel.displayResult(res);
                    else resultPanel.setError("Operation failed.");
                } catch (Exception ex) { resultPanel.setError(ex.getMessage()); }
            }
        };
        worker.execute();
    }

    private void reset() {
        operationBox.setSelectedIndex(0);
        for (int i = 0; i < fieldChecks.length; i++) fieldChecks[i].setSelected(i < 3);
        resultPanel.clear();
        if (resultDialog != null) resultDialog.setVisible(false);
        updateExplanation();
    }

    private void updateExplanation() {
        String op = (String) operationBox.getSelectedItem();
        switch (op) {
            case "Projection":
                explanationArea.setText("Projection π:\nExtract specified columns.\nDoes NOT remove duplicates by default.\nCost: O(n) scan.");
                break;
            case "Dedup by Sort":
                explanationArea.setText("Duplicate Elimination (Sort):\n1. Project columns\n2. Sort projected tuples\n3. Scan: skip consecutive duplicates\nCost: O(n log n) sort + O(n) scan.");
                break;
            case "Dedup by Hash":
                explanationArea.setText("Duplicate Elimination (Hash):\n1. Project columns\n2. Hash each tuple → insert if unseen\nCost: O(n) average. Good when hash table fits in memory.");
                break;
            case "UNION":
                explanationArea.setText("R UNION S:\nCombines R and S, removes duplicates.\nSplit employees into R (first half) and S (second half).\nCost: sort/hash both relations + merge.");
                break;
            case "UNION ALL":
                explanationArea.setText("R UNION ALL S:\nCombines R and S, keeps all duplicates.\nFaster than UNION (no deduplication).\nCost: O(|R| + |S|).");
                break;
            case "INTERSECT":
                explanationArea.setText("R INTERSECT S:\nReturns tuples present in BOTH R and S.\nDemo: R = first 2/3, S = last 2/3 (overlapping middle).\nImplemented using hash join approach.");
                break;
            case "SET DIFFERENCE":
                explanationArea.setText("R - S (Set Difference):\nReturns tuples in R but NOT in S.\nDemo: R = first half, S = overlapping set.\nBuild hash of S, scan R and exclude matches.");
                break;
            case "CARTESIAN PRODUCT":
                explanationArea.setText("R × S (Cartesian Product):\nAll combinations of R and S tuples.\n|R| × |S| = enormous result set!\nCost: O(|R| × |S|). Avoid without WHERE clause!\nDisplay limited to first 200 rows.");
                break;
        }
    }
}