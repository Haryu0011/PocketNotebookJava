package gradle_noteapp.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import gradle_noteapp.search.SearchResult;

import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.text.DecimalFormat;

/**
 * Compact "Stats for Nerds" overlay showing measurements from the latest
 * Search, Replace, or Replace All operation.
 */
public class AnalyticsPanel extends JPanel {
    private final JLabel algorithmValue = new JLabel("-");
    private final JLabel documentSizeValue = new JLabel("-");
    private final JLabel patternLengthValue = new JLabel("-");
    private final JLabel matchCountValue = new JLabel("-");
    private final JLabel executionValue = new JLabel("-");
    private final JLabel comparisonsValue = new JLabel("-");
    private final JLabel complexityValue = new JLabel("-");
    private final JLabel spaceValue = new JLabel("-");
    private final JLabel header = new JLabel("SEARCH ENGINE STATS");
    private Runnable onClose;

    private static final DecimalFormat NUMBER = new DecimalFormat("#,##0");

    public AnalyticsPanel() {
        super(new BorderLayout(6, 6));
        setOpaque(true);
        setBackground(new Color(25, 25, 25, 235));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(125, 125, 125)),
                BorderFactory.createEmptyBorder(9, 10, 9, 10)));

        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 11f));

        JPanel rows = new JPanel(new java.awt.GridLayout(0, 2, 12, 4));
        rows.setOpaque(false);
        addRow(rows, "Algorithm", algorithmValue);
        addRow(rows, "Document", documentSizeValue);
        addRow(rows, "Pattern length", patternLengthValue);
        addRow(rows, "Matches", matchCountValue);
        addRow(rows, "Execution", executionValue);
        addRow(rows, "Character comparisons", comparisonsValue);
        addRow(rows, "Time complexity", complexityValue);
        addRow(rows, "Auxiliary space", spaceValue);

        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setOpaque(false);
        headerBar.add(header, BorderLayout.CENTER);

        JButton closeButton = new JButton("×");
        closeButton.setToolTipText("Close analytics overlay");
        closeButton.setFocusable(false);
        closeButton.setForeground(Color.WHITE);
        closeButton.setFont(closeButton.getFont().deriveFont(Font.BOLD, 14f));
        closeButton.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 2));
        closeButton.setContentAreaFilled(false);

        closeButton.addActionListener(e -> {
            if (onClose != null) {
                onClose.run();
            } else {
                setVisible(false);
            }
        });

        headerBar.add(closeButton, BorderLayout.EAST);

        add(headerBar, BorderLayout.NORTH);
        add(rows, BorderLayout.CENTER);
        setToolTipText("Measurements from the most recent search operation");
    }

    private void addRow(JPanel panel, String label, JLabel value) {
        JLabel name = new JLabel(label);
        name.setForeground(new Color(205, 205, 205));
        name.setFont(name.getFont().deriveFont(10f));
        value.setForeground(Color.WHITE);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 10f));
        panel.add(name);
        panel.add(value);
    }

    public void updateMetrics(SearchResult result, String document, String pattern) {
        algorithmValue.setText(result.algorithmName());
        long bytes = document.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        documentSizeValue.setText(formatBytes(bytes));
        patternLengthValue.setText(NUMBER.format(pattern.length()) + " chars");
        matchCountValue.setText(NUMBER.format(result.matchCount()));
        executionValue.setText(formatDuration(result.executionTimeNanos()));
        comparisonsValue.setText(NUMBER.format(result.characterComparisons()));
        complexityValue.setText(complexityFor(result.algorithmName()));
        spaceValue.setText(spaceFor(result.algorithmName()));
        revalidate();
        repaint();
    }

    private String complexityFor(String algorithm) {
        if (algorithm.startsWith("Naive")) return "O(n × m)";
        if (algorithm.startsWith("Boyer-Moore")) return "O(n × m) worst";
        return "O(n + m)";
    }

    private String spaceFor(String algorithm) {
        if (algorithm.startsWith("Naive")) return "O(1)";
        if (algorithm.startsWith("Boyer-Moore")) return "O(Σ)";
        return "O(m)";
    }

    private String formatDuration(long nanos) {
        if (nanos < 1_000) return nanos + " ns";
        if (nanos < 1_000_000) return String.format("%.2f µs", nanos / 1_000.0);
        return String.format("%.2f ms", nanos / 1_000_000.0);
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }

    public void setOnClose(Runnable onClose) {
    this.onClose = onClose;
    }
}
