package com.queryprocessing.view;

import com.queryprocessing.model.QueryResult;
import com.queryprocessing.model.QueryStep;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * View: Reusable result panel showing data table, steps, and metrics.
 */
public class ResultPanel extends JPanel {
    private JTable dataTable;
    private JTextArea stepsArea;
    private JTextArea metricsArea;
    private JLabel statusLabel;
    private DefaultTableModel tableModel;

    /**
     * Compact mode: Steps and Metrics are shown as tabs under the table (used when
     * two results sit side by side).
     */
    private final boolean compact;

    public ResultPanel() {
        this(false);
    }

    public ResultPanel(boolean compact) {
        this.compact = compact;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Results"));
        buildUI();
    }

    
    // Styles a table header so column names are ALWAYS visible.
    // The header is drawn by our own renderer (opaque blue background + white bold
    // text), because
    // setBackground/setForeground on the JTableHeader is ignored by some
    // look-and-feels (e.g. Windows),
    // which left white text on a light background that only showed on mouse hover.
    
    public static void styleHeader(JTable table) {
        javax.swing.table.DefaultTableCellRenderer renderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setText(value == null ? "" : value.toString());
                setOpaque(true);
                setBackground(new Color(70, 130, 180));
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD, 14f));
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(45, 95, 140)));
                return this;
            }
        };
        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(renderer);
        header.setOpaque(true);
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 32));
    }

    private void buildUI() {
        // Status bar
        statusLabel = new JLabel("Ready.");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 15f));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        add(statusLabel, BorderLayout.NORTH);

        // Center: split between table and text areas
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        mainSplit.setResizeWeight(0.55);
        mainSplit.setDividerSize(8);
        mainSplit.setContinuousLayout(true);
        if (!compact)
            setPreferredSize(new Dimension(900, 650));

        // Data table
        tableModel = new DefaultTableModel();
        dataTable = new JTable(tableModel);
        dataTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        dataTable.setGridColor(Color.LIGHT_GRAY);
        dataTable.setShowGrid(true);
        dataTable.setFont(dataTable.getFont().deriveFont(14f));
        dataTable.setRowHeight(28);
        dataTable.setFillsViewportHeight(true);
        styleHeader(dataTable);
        JScrollPane tableScroll = new JScrollPane(dataTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Query Results"));
        mainSplit.setTopComponent(tableScroll);

        // Bottom: steps + metrics side by side
        JSplitPane bottomSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        bottomSplit.setResizeWeight(0.6);
        bottomSplit.setDividerSize(8);
        bottomSplit.setContinuousLayout(true);

        stepsArea = new JTextArea();
        stepsArea.setEditable(false);
        stepsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        stepsArea.setBackground(new Color(248, 248, 255));
        stepsArea.setMargin(new Insets(6, 8, 6, 8));
        JScrollPane stepsScroll = new JScrollPane(stepsArea);
        stepsScroll.setPreferredSize(new Dimension(520, 260));
        stepsScroll.setBorder(BorderFactory.createTitledBorder("Execution Steps"));

        metricsArea = new JTextArea();
        metricsArea.setEditable(false);
        metricsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        metricsArea.setBackground(new Color(255, 255, 240));
        metricsArea.setMargin(new Insets(6, 8, 6, 8));
        metricsArea.setLineWrap(true);
        metricsArea.setWrapStyleWord(true);
        JScrollPane metricsScroll = new JScrollPane(metricsArea);
        metricsScroll.setPreferredSize(new Dimension(380, 260));
        metricsScroll.setBorder(BorderFactory.createTitledBorder("Performance Metrics"));

        if (compact) {
            stepsScroll.setBorder(BorderFactory.createEmptyBorder());
            metricsScroll.setBorder(BorderFactory.createEmptyBorder());
            stepsScroll.setPreferredSize(new Dimension(300, 200));
            metricsScroll.setPreferredSize(new Dimension(300, 200));
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Execution Steps", stepsScroll);
            tabs.addTab("Performance Metrics", metricsScroll);
            mainSplit.setBottomComponent(tabs);
        } else {
            bottomSplit.setLeftComponent(stepsScroll);
            bottomSplit.setRightComponent(metricsScroll);
            mainSplit.setBottomComponent(bottomSplit);
        }
        add(mainSplit, BorderLayout.CENTER);
    }

    public void displayResult(QueryResult result) {
        if (result == null)
            return;

        // Update table
        tableModel.setColumnIdentifiers(result.getColumnNames());
        tableModel.setRowCount(0);
        for (Object[] row : result.getRows()) {
            tableModel.addRow(row);
        }

        // Update steps
        StringBuilder sb = new StringBuilder();
        for (QueryStep step : result.getSteps()) {
            sb.append(step.toString()).append("\n");
            if (!step.getDataSnapshot().isEmpty()) {
                sb.append("  → ").append(step.getDataSnapshot()).append("\n");
            }
        }
        stepsArea.setText(sb.toString());
        stepsArea.setCaretPosition(0);

        // Update metrics
        if (result.getMetrics() != null) {
            metricsArea.setText(result.getMetrics().getSummary());
        }

        statusLabel.setText(String.format("✓ Query complete. %d rows returned.", result.getRowCount()));
        statusLabel.setForeground(new Color(0, 128, 0));
    }

    public void setStatus(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(Color.DARK_GRAY);
    }

    public void setError(String msg) {
        statusLabel.setText("✗ Error: " + msg);
        statusLabel.setForeground(Color.RED);
        stepsArea.setText("Error: " + msg);
        metricsArea.setText("");
    }

    public void clear() {
        tableModel.setColumnIdentifiers(new Object[] {});
        tableModel.setRowCount(0);
        stepsArea.setText("");
        metricsArea.setText("");
        statusLabel.setText("Ready.");
        statusLabel.setForeground(Color.DARK_GRAY);
    }
}