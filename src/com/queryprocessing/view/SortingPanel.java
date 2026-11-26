package com.queryprocessing.view;

import com.queryprocessing.controller.SortingController;
import com.queryprocessing.model.QueryResult;
import java.awt.*;
import javax.swing.*;

// View: External Sort-Merge panel (Chapter 18.2).
// Results are shown in a separate (modeless) dialog window.
 
public class SortingPanel extends JPanel {
    private SortingController controller;
    private ResultPanel resultPanel;
    private JDialog resultDialog;

    private JComboBox<String> fieldBox;
    private JSpinner bufferSpinner;
    private JSpinner blockSizeSpinner;
    private JButton runBtn, resetBtn;
    private JTextArea theoryArea;

    public SortingPanel(SortingController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("Module 2: External Sort-Merge Algorithm (Chapter 18.2)", SwingConstants.CENTER);
        title.setFont(new Font("Asial", Font.BOLD, 14));
        title.setForeground(new Color(30, 100, 180));
        add(title, BorderLayout.NORTH);

        // Left controls
        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(BorderFactory.createTitledBorder("Sort Configuration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        String[] fields = {"salary", "age", "empid", "name", "department", "city"};
        fieldBox = new JComboBox<>(fields);
        addRow(controls, "Sort Field:", fieldBox, gbc);

        bufferSpinner = new JSpinner(new SpinnerNumberModel(5, 3, 50, 1));
        addRow(controls, "Buffer Blocks (B):", bufferSpinner, gbc);

        blockSizeSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 100, 5));
        addRow(controls, "Records per Block:", blockSizeSpinner, gbc);

        gbc.gridx = 0; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        runBtn = new JButton("▶ Run External Sort");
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

        // Theory explanation (right side)
        theoryArea = new JTextArea();
        theoryArea.setEditable(false);
        theoryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        theoryArea.setBackground(new Color(245, 250, 255));
        theoryArea.setLineWrap(true);
        theoryArea.setWrapStyleWord(true);
        JScrollPane theoryScroll = new JScrollPane(theoryArea);
        theoryScroll.setBorder(BorderFactory.createTitledBorder("Theory (Chapter 18.2)"));

        // Left: configuration + buttons. Right: theory text area.
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(controls, BorderLayout.NORTH);
        leftPanel.setPreferredSize(new Dimension(330, 0));
        add(leftPanel, BorderLayout.WEST);
        add(theoryScroll, BorderLayout.CENTER);

        // Result panel is hosted in a separate dialog (created on first use)
        resultPanel = new ResultPanel();

        // Wire events
        runBtn.addActionListener(e -> run());
        resetBtn.addActionListener(e -> reset());

        updateTheory();
        bufferSpinner.addChangeListener(e -> updateTheory());
        blockSizeSpinner.addChangeListener(e -> updateTheory());
    }

    private void addRow(JPanel panel, String label, JComponent comp, GridBagConstraints gbc) {
        gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(comp, gbc);
        gbc.gridy++;
    }

    // Shows the result in a separate modeless window (created once, reused). 
    private void showResultDialog() {
        if (resultDialog == null) {
            Window owner = SwingUtilities.getWindowAncestor(this);
            resultDialog = new JDialog(owner, "External Sort Result", Dialog.ModalityType.MODELESS);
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
        String field = (String) fieldBox.getSelectedItem();
        int buffers = (int) bufferSpinner.getValue();
        int blockSize = (int) blockSizeSpinner.getValue();

        showResultDialog();
        resultPanel.setStatus("Running External Sort-Merge...");

        SwingWorker<QueryResult, Void> worker = new SwingWorker<>() {
            @Override protected QueryResult doInBackground() {
                return controller.runExternalSort(field, buffers, blockSize);
            }
            @Override protected void done() {
                try {
                    QueryResult res = get();
                    if (res != null) resultPanel.displayResult(res);
                    else resultPanel.setError("Sort failed.");
                } catch (Exception ex) { resultPanel.setError(ex.getMessage()); }
            }
        };
        worker.execute();
    }

    private void reset() {
        fieldBox.setSelectedIndex(0);
        bufferSpinner.setValue(5);
        blockSizeSpinner.setValue(10);
        resultPanel.clear();
        if (resultDialog != null) resultDialog.setVisible(false);
        updateTheory();
    }

    private void updateTheory() {
        int B = (int) bufferSpinner.getValue();
        int bs = (int) blockSizeSpinner.getValue();
        theoryArea.setText(
            "External Sort-Merge Algorithm\n" +
            "=====================================\n\n" +
            "Phase 1 – Create Sorted Runs:\n" +
            "  - Load B blocks of data into buffer\n" +
            "  - Sort in memory → one sorted run\n" +
            "  - Write run to 'disk' (simulated)\n" +
            "  - Current config: B=" + B + " blocks × " + bs + " rec/block\n" +
            "  - Run size = " + (B * bs) + " records per run\n\n" +
            "Phase 2+ – Merge Passes:\n" +
            "  - Use B-1 input buffers + 1 output buffer\n" +
            "  - Merge degree = " + (B - 1) + " runs at a time\n\n" +
            "Cost Formula:\n" +
            "  Total I/O = 2b × (1 + [log_{B-1}([b/B])])\n" +
            "  where b = total blocks in relation\n\n" +
            "NOTE: I/O cost is a theoretical estimate.\n" +
            "Java execution time reflects in-memory ops,\n" +
            "not actual disk I/O."
        );
    }
}