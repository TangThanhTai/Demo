package com.queryprocessing.view;

import com.queryprocessing.controller.SelectionController;
import com.queryprocessing.model.QueryResult;
import java.awt.*;
import javax.swing.*;

// View: Selection algorithms panel.
// Results are shown in a separate (modeless) dialog window.

public class SelectionPanel extends JPanel {
    private SelectionController controller;
    private ResultPanel resultPanel;
    private JDialog resultDialog;

    // Input controls
    private JComboBox<String> algorithmBox;
    private JComboBox<String> fieldBox;
    private JComboBox<String> operatorBox;
    private JTextField valueField;
    private JTextField value2Field;
    private JComboBox<String> field2Box;
    private JButton runBtn, resetBtn;
    private JTextArea explanationArea;

    public SelectionPanel(SelectionController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        buildUI();
    }

    private void buildUI() {
        // ---- Top: Title ----
        JLabel title = new JLabel("Module 3: Selection Algorithms (Chapter 18.3)", SwingConstants.CENTER);
        title.setFont(new Font("Asial", Font.BOLD, 18));
        title.setForeground(new Color(30, 100, 180));
        add(title, BorderLayout.NORTH);

        // ---- Left: Controls ----
        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(BorderFactory.createTitledBorder("Algorithm Configuration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        String[] algos = {
                "S1 - Linear Search",
                "S2 - Binary Search",
                "S3 - Primary Index",
                "S4 - Clustering Index",
                "S6 - B+-Tree Index",
                "S7 - Bitmap Index",
                "Conjunctive (AND)",
                "Disjunctive (OR)"
        };
        algorithmBox = new JComboBox<>(algos);
        addLabeledControl(controls, "Algorithm:", algorithmBox, gbc);

        String[] fields = { "empid", "name", "department", "deptid", "salary", "age", "city", "projectid" };
        fieldBox = new JComboBox<>(fields);
        fieldBox.setSelectedItem("salary");
        addLabeledControl(controls, "Field:", fieldBox, gbc);

        String[] operators = { "=", ">", "<", ">=", "<=", "!=", "contains" };
        operatorBox = new JComboBox<>(operators);
        operatorBox.setSelectedItem(">");
        addLabeledControl(controls, "Operator:", operatorBox, gbc);

        valueField = new JTextField("50000");
        addLabeledControl(controls, "Value:", valueField, gbc);

        field2Box = new JComboBox<>(fields);
        field2Box.setSelectedItem("department");
        addLabeledControl(controls, "Field 2 (AND/OR):", field2Box, gbc);

        value2Field = new JTextField("Engineering");
        addLabeledControl(controls, "Value 2 (AND/OR):", value2Field, gbc);

        // Run / Reset buttons
        gbc.gridy++;
        gbc.gridwidth = 1;
        runBtn = new JButton("▶ Run");
        runBtn.setOpaque(true);
        runBtn.setRolloverEnabled(false);
        runBtn.setContentAreaFilled(true);
        runBtn.setBorderPainted(false);
        runBtn.setBackground(new Color(70, 130, 180));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFocusPainted(false);
        controls.add(runBtn, gbc);

        gbc.gridx = 1;
        resetBtn = new JButton("↺ Reset");
        resetBtn.setFocusPainted(false);
        controls.add(resetBtn, gbc);

        // ---- Right: Explanation ----
        explanationArea = new JTextArea(12, 24);
        explanationArea.setEditable(false);
        explanationArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        explanationArea.setBackground(new Color(245, 250, 255));
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        JScrollPane expScroll = new JScrollPane(explanationArea);
        expScroll.setBorder(BorderFactory.createTitledBorder("Algorithm Explanation"));

        // Left: configuration + buttons. Right: explanation text area.
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(controls, BorderLayout.NORTH);
        leftPanel.setPreferredSize(new Dimension(450, 0));
        add(leftPanel, BorderLayout.WEST);
        add(expScroll, BorderLayout.CENTER);

        // Result panel is hosted in a separate dialog (created on first use)
        resultPanel = new ResultPanel();

        // ---- Wire events ----
        algorithmBox.addActionListener(e -> updateExplanation());
        runBtn.addActionListener(e -> run());
        resetBtn.addActionListener(e -> reset());

        updateExplanation();
    }

    private void addLabeledControl(JPanel panel, String label, JComponent comp, GridBagConstraints gbc) {
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(comp, gbc);
        gbc.gridy++;
    }

    // Shows the result in a separate modeless window (created once, reused). 
    private void showResultDialog() {
        if (resultDialog == null) {
            Window owner = SwingUtilities.getWindowAncestor(this);
            resultDialog = new JDialog(owner, "Selection Result", Dialog.ModalityType.MODELESS);
            resultDialog.setLayout(new BorderLayout());
            resultDialog.add(resultPanel, BorderLayout.CENTER);
            resultDialog.setSize(900, 500);
            resultDialog.setLocationRelativeTo(this);
            resultDialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        }
        if (!resultDialog.isVisible()) resultDialog.setVisible(true);
        resultDialog.toFront();
    }

    private void run() {
        String algo = (String) algorithmBox.getSelectedItem();
        String field = (String) fieldBox.getSelectedItem();
        String op = (String) operatorBox.getSelectedItem();
        String value = valueField.getText().trim();

        if (value.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search value.");
            return;
        }

        showResultDialog();
        resultPanel.setStatus("Running " + algo + "...");

        SwingWorker<QueryResult, Void> worker = new SwingWorker<>() {
            @Override
            protected QueryResult doInBackground() {
                try {
                    switch (algo) {
                        case "S1 - Linear Search":
                            return controller.runLinearSearch(field, op, value);
                        case "S2 - Binary Search":
                            return controller.runBinarySearch(field, value);
                        case "S3 - Primary Index":
                            return controller.runPrimaryIndex(Integer.parseInt(value));
                        case "S4 - Clustering Index":
                            return controller.runClusteringIndex(field, value);
                        case "S6 - B+-Tree Index":
                            return controller.runBPlusTree(field, value);
                        case "S7 - Bitmap Index":
                            return controller.runBitmapIndex(field, value);
                        case "Conjunctive (AND)":
                            return controller.runConjunctive(field, value,
                                    (String) field2Box.getSelectedItem(), value2Field.getText().trim());
                        case "Disjunctive (OR)":
                            return controller.runDisjunctive(field, value,
                                    (String) field2Box.getSelectedItem(), value2Field.getText().trim());
                        default:
                            return controller.runLinearSearch(field, op, value);
                    }
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Giá trị không hợp lệ: " + value);
                }
            }

            @Override
            protected void done() {
                try {
                    QueryResult res = get();
                    if (res != null)
                        resultPanel.displayResult(res);
                    else
                        resultPanel.setError("Algorithm execution failed.");
                } catch (Exception ex) {
                    Throwable c = ex.getCause() != null ? ex.getCause() : ex;
                    resultPanel.setError(c.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void reset() {
        valueField.setText("50000");
        value2Field.setText("Engineering");
        fieldBox.setSelectedItem("salary");
        field2Box.setSelectedItem("department");
        operatorBox.setSelectedItem(">");
        algorithmBox.setSelectedIndex(0);
        resultPanel.clear();
        if (resultDialog != null) resultDialog.setVisible(false);
        updateExplanation();
    }

    private void updateExplanation() {
        String algo = (String) algorithmBox.getSelectedItem();
        String exp = getExplanation(algo);
        explanationArea.setText(exp);
        boolean isCompound = algo.contains("AND") || algo.contains("OR");
        field2Box.setEnabled(isCompound);
        value2Field.setEnabled(isCompound);
    }

    private String getExplanation(String algo) {
        switch (algo) {
            case "S1 - Linear Search":
                return "S1: Linear Search\n- Scans every record from start to end.\n- Works on any data, ordered or not.\n- Cost: b block accesses (b = total blocks).\n- Suitable when: no index, small table, or query returns many rows.";
            case "S2 - Binary Search":
                return "S2: Binary Search\n- Requires sorted data on the search field.\n- Halves the search space each step.\n- Cost: [log₂(b)] block accesses.\n- Only for equality or range on ordering field.";
            case "S3 - Primary Index":
                return "S3: Primary Index\n- An ordered index on the primary key.\n- Each index entry points to a data block.\n- Cost: tree height + 1 block access.\n- Returns exactly 1 record (key is unique).";
            case "S4 - Clustering Index":
                return "S4: Clustering Index\n- Index on a non-key attribute, records stored in order.\n- After finding first match, records are contiguous.\n- Cost: index traversal + [s/bfr] blocks (s = matches).\n- Efficient for equality conditions on clustering field.";
            case "S6 - B+-Tree Index":
                return "S6: B+-Tree Index\n- Dynamic, balanced tree; most common index structure.\n- Supports equality and range queries.\n- Cost: tree height + leaf blocks.\n- Handles insertions/deletions efficiently.";
            case "S7 - Bitmap Index":
                return "S7: Bitmap Index\n- One bit per record per distinct value.\n- Bitwise AND for conjunctive, OR for disjunctive.\n- Very compact for low-cardinality attributes.\n- Fast for read-heavy analytical queries.";
            case "Conjunctive (AND)":
                return "Conjunctive Selection:\n- Apply most selective condition first.\n- Use index on most selective attribute.\n- Then filter result set by remaining conditions.\n- Cost: depends on the most selective index.";
            case "Disjunctive (OR)":
                return "Disjunctive Selection:\n- If ANY condition lacks an index → full scan required.\n- If all conditions are indexed: union of index results.\n- Bitmap index excels here (bitwise OR).";
            default:
                return "";
        }
    }
}