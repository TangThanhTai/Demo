package com.queryprocessing.view;

import java.awt.*;
import javax.swing.*;

// View: Dashboard / Overview panel showing query processing pipeline.
// Visualizes the 8-step query processing flow from Chapter 18.

public class DashboardPanel extends JPanel {

    private static final String[] STEPS = {
            "1. SQL Query",
            "2. Scanner / Parser / Validator",
            "3. Intermediate Form (Relational Algebra)",
            "4. Query Optimizer",
            "5. Execution Plan",
            "6. Query Code Generator",
            "7. Runtime Database Processor",
            "8. Query Result"
    };

    private static final String[] DESCRIPTIONS = {
            "User submits a high-level SQL query to the DBMS.",
            "The query is scanned for tokens, parsed into a syntax tree,\nand validated against the schema (table/column existence, types).",
            "SQL is converted to an internal form such as a relational algebra\nexpression tree (e.g., σ, π, ⋈ operators).",
            "The optimizer explores equivalent query plans and estimates costs\nusing statistics. Applies heuristic and cost-based strategies.",
            "The best execution plan is selected: which algorithm to use for\neach operator (e.g., hash join vs. nested-loop join).",
            "The plan is compiled into executable code or instructions\nfor the runtime processor.",
            "The query code is executed against the actual data.\nUses buffer manager, access methods, and concurrency control.",
            "The final result set is returned to the user/application."
    };

    private JTextArea sqlInputArea;
    private JTextArea outputArea;
    private JPanel flowPanel;
    private JButton simulateBtn;

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel title = new JLabel("Chapter 18 – Query Processing Pipeline Overview", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(30, 100, 180));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Left: SQL input + simulate button
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("SQL Query Input (Simulation)"));
        leftPanel.setPreferredSize(new Dimension(390, 0));

        sqlInputArea = new JTextArea(
                "SELECT e.name, e.salary, d.deptname\n" +
                        "FROM employee e\n" +
                        "JOIN department d ON e.deptid = d.deptid\n" +
                        "WHERE e.salary > 50000\n" +
                        "ORDER BY e.salary DESC;");
        sqlInputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        sqlInputArea.setRows(8);
        sqlInputArea.setMargin(new Insets(6, 8, 6, 8));
        leftPanel.add(new JScrollPane(sqlInputArea), BorderLayout.CENTER);

        simulateBtn = new JButton("▶  Simulate Query Processing");
        simulateBtn.setOpaque(true);
        simulateBtn.setRolloverEnabled(false);
        simulateBtn.setContentAreaFilled(true);
        simulateBtn.setBorderPainted(false);
        simulateBtn.setBackground(new Color(70, 130, 180));
        simulateBtn.setForeground(Color.WHITE);
        simulateBtn.setFont(simulateBtn.getFont().deriveFont(Font.BOLD, 15f));
        simulateBtn.setFocusPainted(false);
        simulateBtn.setPreferredSize(new Dimension(0, 42));
        leftPanel.add(simulateBtn, BorderLayout.SOUTH);

        // Center: Flow diagram
        flowPanel = buildFlowPanel();

        // Right: Output / explanation
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        outputArea.setBackground(new Color(248, 252, 255));
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(BorderFactory.createTitledBorder("Step-by-Step Explanation"));
        outputArea.setMargin(new Insets(6, 8, 6, 8));
        outputScroll.setPreferredSize(new Dimension(450, 0));

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setLeftComponent(leftPanel);
        mainSplit.setRightComponent(outputScroll);
        mainSplit.setResizeWeight(0.4); // SQL input 40% / explanation 60% of the extra width
        mainSplit.setDividerSize(8);
        mainSplit.setContinuousLayout(true);

        JSplitPane outerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        outerSplit.setLeftComponent(mainSplit);
        outerSplit.setRightComponent(flowPanel);
        outerSplit.setResizeWeight(1.0); // flow column keeps its small fixed width; the other two columns take the rest
        outerSplit.setDividerSize(8);
        outerSplit.setContinuousLayout(true);

        add(outerSplit, BorderLayout.CENTER);

        // Wire up button
        simulateBtn.addActionListener(e -> simulateQueryProcessing());

        // Show default explanation
        showAllSteps();
    }

    private JPanel buildFlowPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawFlow((Graphics2D) g);
            }
        };
        panel.setBorder(BorderFactory.createTitledBorder("Flow (Fig. 18.1)"));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setMinimumSize(new Dimension(240, 0));
        return panel;
    }

    private void drawFlow(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = flowPanel.getWidth();
        int x = 14;
        int boxW = w - 2 * x;
        int gap = 16;
        int n = STEPS.length;
        // boxes share the available height, clamped to a comfortable range
        int boxH = Math.max(44, Math.min(64, (flowPanel.getHeight() - 40 - (n - 1) * gap) / n));
        int totalH = n * boxH + (n - 1) * gap;
        int startY = Math.max(24, (flowPanel.getHeight() - totalH) / 2);

        Color[] colors = {
                new Color(173, 216, 230), new Color(144, 238, 144), new Color(255, 255, 153),
                new Color(255, 200, 100), new Color(200, 150, 255), new Color(255, 180, 180),
                new Color(180, 230, 180), new Color(255, 215, 0)
        };

        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();

        for (int i = 0; i < n; i++) {
            int y = startY + i * (boxH + gap);
            g.setColor(colors[i]);
            g.fillRoundRect(x, y, boxW, boxH, 14, 14);
            g.setColor(Color.DARK_GRAY);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(x, y, boxW, boxH, 14, 14);

            // word-wrap the label inside the box (max 2 lines)
            java.util.List<String> lines = wrap(STEPS[i], fm, boxW - 16);
            int lineH = fm.getHeight();
            int textY = y + (boxH - lines.size() * lineH) / 2 + fm.getAscent();
            g.setColor(Color.BLACK);
            for (String line : lines) {
                g.drawString(line, x + 8, textY);
                textY += lineH;
            }

            // Arrow
            if (i < n - 1) {
                int arrowY = y + boxH;
                int cx = x + boxW / 2;
                g.setColor(new Color(70, 130, 180));
                g.setStroke(new BasicStroke(2f));
                g.drawLine(cx, arrowY, cx, arrowY + gap - 2);
                int[] ax = { cx - 5, cx, cx + 5 };
                int[] ay = { arrowY + gap - 7, arrowY + gap, arrowY + gap - 7 };
                g.fillPolygon(ax, ay, 3);
            }
        }
    }

    // Splits text into lines that fit maxWidth (breaks on spaces).
    private static java.util.List<String> wrap(String text, FontMetrics fm, int maxWidth) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(candidate) <= maxWidth || cur.length() == 0) {
                cur = new StringBuilder(candidate);
            } else {
                lines.add(cur.toString());
                cur = new StringBuilder(word);
            }
        }
        if (cur.length() > 0)
            lines.add(cur.toString());
        return lines;
    }

    private void simulateQueryProcessing() {
        String sql = sqlInputArea.getText().trim();
        if (sql.isEmpty()) {
            outputArea.setText("Please enter a SQL query.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== QUERY PROCESSING SIMULATION ===\n\n");
        sb.append("Input SQL:\n").append(sql).append("\n\n");
        sb.append("────────────────────────────────────\n\n");

        // Step 1: SQL
        sb.append(STEPS[0]).append("\n");
        sb.append(DESCRIPTIONS[0]).append("\n\n");

        // Step 2: Parsing
        sb.append(STEPS[1]).append("\n");
        sb.append(DESCRIPTIONS[1]).append("\n");
        sb.append("Tokens identified: SELECT, FROM, JOIN, WHERE, ORDER BY\n\n");

        // Step 3: Relational Algebra
        sb.append(STEPS[2]).append("\n");
        sb.append(DESCRIPTIONS[2]).append("\n");
        sb.append("Expression tree:\n");
        sb.append("  π(name, salary, deptname)\n");
        sb.append("    └─ σ(salary > 50000)\n");
        sb.append("         └─ ⋈ (e.deptid = d.deptid)\n");
        sb.append("              ├─ Employee\n");
        sb.append("              └─ Department\n\n");

        // Step 4: Optimizer
        sb.append(STEPS[3]).append("\n");
        sb.append(DESCRIPTIONS[3]).append("\n");
        sb.append("Heuristic: Push σ before ⋈ to reduce tuple count.\n");
        sb.append("Cost estimate: Hash Join < Sort-Merge Join for this dataset.\n\n");

        // Step 5: Plan
        sb.append(STEPS[4]).append("\n");
        sb.append(DESCRIPTIONS[4]).append("\n");
        sb.append("Selected plan:\n");
        sb.append("  1. Scan Employee; apply σ(salary > 50000)\n");
        sb.append("  2. Scan Department\n");
        sb.append("  3. Hash Join on deptid\n");
        sb.append("  4. Project (name, salary, deptname)\n");
        sb.append("  5. Sort by salary DESC\n\n");

        // Step 6
        sb.append(STEPS[5]).append("\n").append(DESCRIPTIONS[5]).append("\n\n");

        // Step 7
        sb.append(STEPS[6]).append("\n").append(DESCRIPTIONS[6]).append("\n\n");

        // Step 8
        sb.append(STEPS[7]).append("\n").append(DESCRIPTIONS[7]).append("\n");
        sb.append("Result: Matching employee rows with department information.\n");

        outputArea.setText(sb.toString());
        outputArea.setCaretPosition(0);
        flowPanel.repaint();
    }

    private void showAllSteps() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== QUERY PROCESSING STAGES (Chapter 18) ===\n\n");
        for (int i = 0; i < STEPS.length; i++) {
            sb.append(STEPS[i]).append("\n");
            sb.append(DESCRIPTIONS[i]).append("\n\n");
            sb.append("────────────────────────────────────\n\n");
        }
        sb.append("Click '▶ Simulate' to see step-by-step processing for a sample query.");
        outputArea.setText(sb.toString());
        outputArea.setCaretPosition(0);
    }
}