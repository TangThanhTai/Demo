package com.queryprocessing.view;

import com.queryprocessing.controller.JoinController;
import com.queryprocessing.model.QueryResult;
import java.awt.*;
import javax.swing.*;

// View: Join algorithms panel (Chapter 18.4).
// Results are shown in a separate (modeless) dialog window.

public class JoinPanel extends JPanel {
    private JoinController controller;
    private ResultPanel resultPanel;
    private JDialog resultDialog;

    private JComboBox<String> algorithmBox;
    private JComboBox<String> joinTypeBox;
    private JButton runBtn, resetBtn;
    private JTextArea explanationArea;

    public JoinPanel(JoinController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Module 4: Join Algorithms (Chapter 18.4)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(new Color(30, 100, 180));
        add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(BorderFactory.createTitledBorder("Join Configuration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        String[] algos = {
            "J1 - Nested-Loop Join",
            "J2 - Index-Based NL Join",
            "J3 - Sort-Merge Join",
            "J4 - Hash Join",
            "J5 - Hybrid Hash Join"
        };
        algorithmBox = new JComboBox<>(algos);
        addRow(controls, "Algorithm:", algorithmBox, gbc);

        String[] joinTypes = {"INNER", "LEFT", "RIGHT", "FULL"};
        joinTypeBox = new JComboBox<>(joinTypes);
        addRow(controls, "Join Type (NL only):", joinTypeBox, gbc);

        JLabel joinAttr = new JLabel("Join: Employee.deptId = Department.deptId");
        joinAttr.setFont(joinAttr.getFont().deriveFont(Font.ITALIC));
        gbc.gridx = 0; gbc.gridwidth = 2;
        controls.add(joinAttr, gbc);
        gbc.gridy++;

        JPanel btnPanel = new JPanel(new FlowLayout());
        runBtn = new JButton("▶ Run Join");
        runBtn.setOpaque(true);
        runBtn.setRolloverEnabled(false);
        runBtn.setContentAreaFilled(true);
        runBtn.setBorderPainted(false);
        runBtn.setBackground(new Color(70, 130, 180));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFocusPainted(false);
        resetBtn = new JButton("↺ Reset");
        resetBtn.setFocusPainted(false);
        btnPanel.add(runBtn);
        btnPanel.add(resetBtn);
        controls.add(btnPanel, gbc);
        gbc.gridy++;

        explanationArea = new JTextArea();
        explanationArea.setEditable(false);
        explanationArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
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

        algorithmBox.addActionListener(e -> updateExplanation());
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
            resultDialog = new JDialog(owner, "Join Result", Dialog.ModalityType.MODELESS);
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
        String joinType = (String) joinTypeBox.getSelectedItem();

        showResultDialog();
        resultPanel.setStatus("Running " + algo + "...");

        SwingWorker<QueryResult, Void> worker = new SwingWorker<>() {
            @Override protected QueryResult doInBackground() {
                switch (algo) {
                    case "J1 - Nested-Loop Join":    return controller.runNestedLoop(joinType);
                    case "J2 - Index-Based NL Join": return controller.runIndexBasedNL();
                    case "J3 - Sort-Merge Join":     return controller.runSortMerge();
                    case "J4 - Hash Join":           return controller.runHashJoin();
                    case "J5 - Hybrid Hash Join":    return controller.runHybridHash();
                    default: return controller.runNestedLoop("INNER");
                }
            }
            @Override protected void done() {
                try {
                    QueryResult res = get();
                    if (res != null) resultPanel.displayResult(res);
                    else resultPanel.setError("Join failed.");
                } catch (Exception ex) { resultPanel.setError(ex.getMessage()); }
            }
        };
        worker.execute();
    }

    private void reset() {
        algorithmBox.setSelectedIndex(0);
        joinTypeBox.setSelectedIndex(0);
        resultPanel.clear();
        if (resultDialog != null) resultDialog.setVisible(false);
        updateExplanation();
    }

    private void updateExplanation() {
        String algo = (String) algorithmBox.getSelectedItem();
        switch (algo) {
            case "J1 - Nested-Loop Join":
                explanationArea.setText("J1: Nested-Loop Join\n" +
                    "For each record r ∈ R:\n  For each record s ∈ S:\n    if r.deptId = s.deptId → output\n\n" +
                    "Cost: b_R + n_R × b_S\n(n_R = number of outer tuples)\n\n" +
                    "Supports all join types: INNER, LEFT, RIGHT, FULL.\n" +
                    "Inefficient for large tables but simple to implement.");
                break;
            case "J2 - Index-Based NL Join":
                explanationArea.setText("J2: Index-Based Nested-Loop Join\n" +
                    "Build hash/index on inner table S.\n" +
                    "For each r ∈ R: probe index → O(1) lookup.\n\n" +
                    "Cost: b_R + n_R × index_cost\n≈ b_R + b_S (if B+-tree)\n\n" +
                    "Much faster than plain nested-loop when index fits in memory.");
                break;
            case "J3 - Sort-Merge Join":
                explanationArea.setText("J3: Sort-Merge Join\n" +
                    "Phase 1: Sort both R and S on join attribute.\n" +
                    "Phase 2: Single merge pass.\n\n" +
                    "Cost: sort(R) + sort(S) + b_R + b_S\n\n" +
                    "Best when: data is already sorted (e.g., clustered index).\n" +
                    "Only works for equi-joins.");
                break;
            case "J4 - Hash Join":
                explanationArea.setText("J4: Hash Join\n" +
                    "Phase 1 (Partition): hash both R and S into k buckets.\n" +
                    "Phase 2 (Build & Probe): for each bucket, build hash table on S, probe with R.\n\n" +
                    "Cost: 3(b_R + b_S)\n\n" +
                    "Best for large equi-joins when no index exists.\n" +
                    "Requires bucket of S to fit in memory.");
                break;
            case "J5 - Hybrid Hash Join":
                explanationArea.setText("J5: Hybrid Hash Join\n" +
                    "Improvement: keep partition 0 in memory buffer.\n" +
                    "While partitioning S → probe partition 0 immediately.\n\n" +
                    "Cost: < 3(b_R + b_S) (saves 1/k I/O rounds)\n\n" +
                    "More efficient than plain Hash Join when buffer is large enough.\n" +
                    "Common in production DBMS.");
                break;
        }
    }
}