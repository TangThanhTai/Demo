package com.queryprocessing.view;

import com.queryprocessing.controller.PipelineController;
import com.queryprocessing.model.QueryResult;
import java.awt.*;
import javax.swing.*;

// View: Pipelining vs Materialization panel (Chapter 18.7).
// Results are shown in separate (modeless) dialog windows.

public class PipelinePanel extends JPanel {
    private PipelineController controller;
    private ResultPanel resultPipeline;
    private ResultPanel resultMaterial;

    private JDialog pipelineDialog, materialDialog;

    private JComboBox<String> deptBox;
    private JTextField salaryField;
    private JButton runPipelineBtn, runMaterialBtn, compareBothBtn, resetBtn;

    public PipelinePanel(PipelineController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Module 7: Pipelining vs Materialization (Chapter 18.7)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(30, 100, 180));
        add(title, BorderLayout.NORTH);

        // Controls (take the whole panel)
        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(BorderFactory.createTitledBorder("Query Parameters"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        String[] depts = { "Engineering", "Marketing", "HR", "Finance", "Operations" };
        deptBox = new JComboBox<>(depts);
        addRow(controls, "Department Filter:", deptBox, gbc);

        salaryField = new JTextField("50000");
        addRow(controls, "Min Salary:", salaryField, gbc);

        // Buttons
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        runPipelineBtn = new JButton("▶ Pipelining");
        runPipelineBtn.setOpaque(true);
        runPipelineBtn.setRolloverEnabled(false);
        runPipelineBtn.setContentAreaFilled(true);
        runPipelineBtn.setBorderPainted(false);
        runPipelineBtn.setBackground(new Color(70, 130, 180));
        runPipelineBtn.setForeground(Color.WHITE);
        runPipelineBtn.setFocusPainted(false);

        runMaterialBtn = new JButton("▶ Materialization");
        runMaterialBtn.setOpaque(true);
        runMaterialBtn.setRolloverEnabled(false);
        runMaterialBtn.setContentAreaFilled(true);
        runMaterialBtn.setBorderPainted(false);
        runMaterialBtn.setBackground(new Color(180, 100, 50));
        runMaterialBtn.setForeground(Color.WHITE);
        runMaterialBtn.setFocusPainted(false);

        compareBothBtn = new JButton("▶ Compare Both");
        compareBothBtn.setOpaque(true);
        compareBothBtn.setRolloverEnabled(false);
        compareBothBtn.setContentAreaFilled(true);
        compareBothBtn.setBorderPainted(false);
        compareBothBtn.setBackground(new Color(60, 150, 60));
        compareBothBtn.setForeground(Color.WHITE);
        compareBothBtn.setFocusPainted(false);

        resetBtn = new JButton("↺ Reset");
        resetBtn.setFocusPainted(false);

        runPipelineBtn.setText("▶  Pipelining");
        runMaterialBtn.setText("▶  Materialization");
        compareBothBtn.setText("▶  Compare Both");
        resetBtn.setText("↺  Reset");
        sizeButton(runPipelineBtn);
        sizeButton(runMaterialBtn);
        sizeButton(compareBothBtn);
        sizeButton(resetBtn);
        btnPanel.add(runPipelineBtn);
        btnPanel.add(runMaterialBtn);
        btnPanel.add(compareBothBtn);
        btnPanel.add(resetBtn);
        controls.add(btnPanel, gbc);
        gbc.gridy++;

        // Concept explanation
        JTextArea conceptArea = new JTextArea(
                "Iterator (Volcano) Model:\n" +
                        "Each operator implements:\n" +
                        "  open()    - initialize\n" +
                        "  getNext() - return next tuple\n" +
                        "  close()   - cleanup\n\n" +
                        "PIPELINE:\n" +
                        "  Records flow tuple-by-tuple\n" +
                        "  through the operator tree.\n" +
                        "  Low memory, high throughput.\n\n" +
                        "MATERIALIZE:\n" +
                        "  Each operator waits for the\n" +
                        "  previous to finish completely.\n" +
                        "  Stores full intermediate results.\n" +
                        "  Higher memory, necessary for\n" +
                        "  blocking ops (e.g., sort, hash).");
        conceptArea.setEditable(false);
        conceptArea.setLineWrap(true);
        conceptArea.setWrapStyleWord(true);
        conceptArea.setMargin(new Insets(8, 10, 8, 10));
        conceptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        conceptArea.setBackground(new Color(245, 250, 255));
        JScrollPane conceptScroll = new JScrollPane(conceptArea);
        conceptScroll.setBorder(BorderFactory.createTitledBorder("Concept (Chapter 18.7)"));

        // Left: parameters + buttons. Right: concept text area.
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(controls, BorderLayout.NORTH);
        leftPanel.setPreferredSize(new Dimension(450, 0));
        add(leftPanel, BorderLayout.WEST);
        add(conceptScroll, BorderLayout.CENTER);

        // Result panels are hosted in separate dialogs (created on first use)
        resultPipeline = new ResultPanel();
        resultMaterial = new ResultPanel();

        // Wire events
        runPipelineBtn.addActionListener(e -> runPipelined());
        runMaterialBtn.addActionListener(e -> runMaterialized());
        compareBothBtn.addActionListener(e -> {
            runPipelined();
            runMaterialized();
        });
        resetBtn.addActionListener(e -> {
            resultPipeline.clear();
            resultMaterial.clear();
            if (pipelineDialog != null)
                pipelineDialog.setVisible(false);
            if (materialDialog != null)
                materialDialog.setVisible(false);
        });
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

    private void runPipelined() {
        String dept = (String) deptBox.getSelectedItem();
        double salary;
        try {
            salary = Double.parseDouble(salaryField.getText().trim());
        } catch (NumberFormatException ex) {
            salary = 50000;
        }
        final double sal = salary;

        if (pipelineDialog == null)
            pipelineDialog = makeDialog("Pipelined Evaluation", resultPipeline, -50);
        showDialog(pipelineDialog);
        resultPipeline.setStatus("Running Pipelined evaluation...");

        SwingWorker<QueryResult, Void> w = new SwingWorker<>() {
            @Override
            protected QueryResult doInBackground() {
                return controller.runPipelined(dept, sal);
            }

            @Override
            protected void done() {
                try {
                    resultPipeline.displayResult(get());
                } catch (Exception ex) {
                    resultPipeline.setError(ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void runMaterialized() {
        String dept = (String) deptBox.getSelectedItem();
        double salary;
        try {
            salary = Double.parseDouble(salaryField.getText().trim());
        } catch (NumberFormatException ex) {
            salary = 50000;
        }
        final double sal = salary;

        if (materialDialog == null)
            materialDialog = makeDialog("Materialized Evaluation", resultMaterial, 50);
        showDialog(materialDialog);
        resultMaterial.setStatus("Running Materialized evaluation...");

        SwingWorker<QueryResult, Void> w = new SwingWorker<>() {
            @Override
            protected QueryResult doInBackground() {
                return controller.runMaterialized(dept, sal);
            }

            @Override
            protected void done() {
                try {
                    resultMaterial.displayResult(get());
                } catch (Exception ex) {
                    resultMaterial.setError(ex.getMessage());
                }
            }
        };
        w.execute();
    }
}