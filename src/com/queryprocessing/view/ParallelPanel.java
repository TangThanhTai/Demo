package com.queryprocessing.view;

import com.queryprocessing.controller.ParallelController;
import com.queryprocessing.model.QueryResult;
import java.awt.*;
import javax.swing.*;


// View: Parallel Query Processing panel (Chapter 18.8).
// Results are shown in separate (modeless) dialog windows.

public class ParallelPanel extends JPanel {
    private ParallelController controller;
    private ResultPanel resultPanel;
    private ResultPanel seqResultPanel;

    private JDialog parallelDialog, seqDialog;

    private JComboBox<String> strategyBox;
    private JComboBox<String> architectureBox;
    private JSpinner workerSpinner;
    private JComboBox<String> filterFieldBox;
    private JTextField filterValueField;
    private JButton runBtn, compareBtn, resetBtn;
    private JTextArea explanationArea;

    public ParallelPanel(ParallelController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Module 8: Parallel Query Processing (Chapter 18.8)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(30, 100, 180));
        add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(BorderFactory.createTitledBorder("Parallel Configuration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        String[] strategies = { "Round-Robin Partitioning", "Range Partitioning", "Hash Partitioning" };
        strategyBox = new JComboBox<>(strategies);
        addRow(controls, "Partitioning:", strategyBox, gbc);

        String[] archs = { "Shared-Memory (simulated)", "Shared-Disk (simulated)", "Shared-Nothing (simulated)" };
        architectureBox = new JComboBox<>(archs);
        addRow(controls, "Architecture:", architectureBox, gbc);

        workerSpinner = new JSpinner(new SpinnerNumberModel(4, 2, 16, 1));
        addRow(controls, "Number of Workers:", workerSpinner, gbc);

        String[] filterFields = { "salary", "age", "empid", "deptid" };
        filterFieldBox = new JComboBox<>(filterFields);
        addRow(controls, "Filter Field:", filterFieldBox, gbc);

        filterValueField = new JTextField("50000");
        addRow(controls, "Filter Value (>=):", filterValueField, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 0, 8));

        runBtn = new JButton("▶ Run Parallel");
        runBtn.setOpaque(true);
        runBtn.setRolloverEnabled(false);
        runBtn.setContentAreaFilled(true);
        runBtn.setBorderPainted(false);
        runBtn.setBackground(new Color(70, 130, 180));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFocusPainted(false);

        compareBtn = new JButton("⟳ vs Sequential");
        compareBtn.setOpaque(true);
        compareBtn.setRolloverEnabled(false);
        compareBtn.setContentAreaFilled(true);
        compareBtn.setBorderPainted(false);
        compareBtn.setBackground(new Color(60, 150, 60));
        compareBtn.setForeground(Color.WHITE);
        compareBtn.setFocusPainted(false);

        resetBtn = new JButton("↺ Reset");
        resetBtn.setFocusPainted(false);
        runBtn.setText("▶  Run Parallel");
        compareBtn.setText("⟳  Run vs Sequential");
        resetBtn.setText("↺  Reset");
        sizeButton(runBtn);
        sizeButton(compareBtn);
        sizeButton(resetBtn);
        btnPanel.add(runBtn);
        btnPanel.add(compareBtn);
        btnPanel.add(resetBtn);
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        controls.add(btnPanel, gbc);
        gbc.gridy++;

        explanationArea = new JTextArea();
        explanationArea.setEditable(false);
        explanationArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setBackground(new Color(245, 250, 255));
        explanationArea.setMargin(new Insets(8, 10, 8, 10));
        explanationArea.setRows(14);
        JScrollPane expScroll = new JScrollPane(explanationArea);
        expScroll.setBorder(BorderFactory.createTitledBorder("Architecture Concepts"));

        // Left: configuration + buttons. Right: architecture concepts text area.
        // Results open in separate windows.
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(controls, BorderLayout.NORTH);
        leftPanel.setPreferredSize(new Dimension(450, 0));
        add(leftPanel, BorderLayout.WEST);
        add(expScroll, BorderLayout.CENTER);

        resultPanel = new ResultPanel();
        seqResultPanel = new ResultPanel();

        strategyBox.addActionListener(e -> updateExplanation());
        architectureBox.addActionListener(e -> updateExplanation());
        runBtn.addActionListener(e -> runParallel());
        compareBtn.addActionListener(e -> {
            runParallel();
            runSequential();
        });
        resetBtn.addActionListener(e -> {
            resultPanel.clear();
            seqResultPanel.clear();
            if (parallelDialog != null)
                parallelDialog.setVisible(false);
            if (seqDialog != null)
                seqDialog.setVisible(false);
        });

        updateExplanation();
    }

    // Gives a button a readable size so its full text is shown. 
    private static void sizeButton(JButton b) {
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setPreferredSize(new Dimension(0, 42));
        b.setMargin(new Insets(4, 8, 4, 8));
    }

    private void addRow(JPanel p, String label, JComponent comp, GridBagConstraints gbc) {
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        p.add(comp, gbc);
        gbc.gridy++;
    }

    // Creates a modeless dialog that hosts a result panel.
    private JDialog makeDialog(String title, ResultPanel panel, int offset) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.MODELESS);
        d.setLayout(new BorderLayout());
        d.add(panel, BorderLayout.CENTER);
        d.setSize(900, 500);
        d.setLocationRelativeTo(this);
        d.setLocation(d.getX() + offset, d.getY() + offset);
        d.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        return d;
    }

    private void showDialog(JDialog d) {
        if (!d.isVisible())
            d.setVisible(true);
        d.toFront();
    }

    private void runParallel() {
        String strategy = (String) strategyBox.getSelectedItem();
        int workers = (int) workerSpinner.getValue();
        String filterField = (String) filterFieldBox.getSelectedItem();
        double filterVal;
        try {
            filterVal = Double.parseDouble(filterValueField.getText().trim());
        } catch (NumberFormatException ex) {
            filterVal = 50000;
        }
        final double fv = filterVal;

        if (parallelDialog == null)
            parallelDialog = makeDialog("Parallel Result", resultPanel, -50);
        showDialog(parallelDialog);
        resultPanel.setStatus("Running parallel (" + strategy + ")...");

        SwingWorker<QueryResult, Void> w = new SwingWorker<>() {
            @Override
            protected QueryResult doInBackground() throws Exception {
                return switch (strategy) {
                    case "Round-Robin Partitioning" -> controller.runRoundRobin(workers, filterField, fv);
                    case "Range Partitioning" -> controller.runRange(workers, filterField, filterField, fv);
                    case "Hash Partitioning" -> controller.runHash(workers, filterField, filterField, fv);
                    default -> controller.runRoundRobin(workers, filterField, fv);
                };
            }

            @Override
            protected void done() {
                try {
                    resultPanel.displayResult(get());
                } catch (Exception ex) {
                    resultPanel.setError(ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void runSequential() {
        String filterField = (String) filterFieldBox.getSelectedItem();
        double filterVal;
        try {
            filterVal = Double.parseDouble(filterValueField.getText().trim());
        } catch (NumberFormatException ex) {
            filterVal = 50000;
        }
        final double fv = filterVal;

        if (seqDialog == null)
            seqDialog = makeDialog("Sequential Result (baseline)", seqResultPanel, 50);
        showDialog(seqDialog);
        seqResultPanel.setStatus("Running sequential baseline...");

        SwingWorker<QueryResult, Void> w = new SwingWorker<>() {
            @Override
            protected QueryResult doInBackground() {
                return controller.runSequential(filterField, fv);
            }

            @Override
            protected void done() {
                try {
                    seqResultPanel.displayResult(get());
                } catch (Exception ex) {
                    seqResultPanel.setError(ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void updateExplanation() {
        String strategy = (String) strategyBox.getSelectedItem();
        String arch = (String) architectureBox.getSelectedItem();
        StringBuilder sb = new StringBuilder();

        sb.append("Architecture: ").append(arch).append("\n\n");

        if (arch.contains("Memory")) {
            sb.append(
                    "Shared-Memory:\nAll processors share one memory space.\nNo data movement cost. High contention at scale.\n\n");
        } else if (arch.contains("Disk")) {
            sb.append(
                    "Shared-Disk:\nAll nodes share disk, each has own memory.\nI/O bottleneck on disk. Cache coherency needed.\n\n");
        } else {
            sb.append(
                    "Shared-Nothing:\nEach node has own memory + disk.\nNo sharing bottleneck. Best for large scale.\nRequires data partitioning.\n\n");
        }

        sb.append("Strategy: ").append(strategy).append("\n");
        switch (strategy) {
            case "Round-Robin Partitioning":
                sb.append(
                        "Distribute records cyclically to workers.\nGuarantees even load. No skew.\nBest for full scans / sequential access patterns.");
                break;
            case "Range Partitioning":
                sb.append(
                        "Assign contiguous value ranges to workers.\nWorkers can be pruned by range predicates.\nMay cause load imbalance (data skew).");
                break;
            case "Hash Partitioning":
                sb.append(
                        "Hash(field) mod N → assign to worker N.\nGood for equi-join parallelism.\nEven distribution for uniform data.");
                break;
        }

        sb.append("\n\nNOTE: Parallelism is simulated using Java\nExecutorService. Not real distributed I/O.");
        explanationArea.setText(sb.toString());
    }
}