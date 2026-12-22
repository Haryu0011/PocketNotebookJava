package gradle_noteapp.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import gradle_noteapp.autocomplete.RecommendationResult;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.text.DecimalFormat;

/** Floating measurements panel for autocomplete index construction and prefix lookup. */
public final class AutocompleteAnalyticsPanel extends JPanel {
    private static final DecimalFormat NUMBER = new DecimalFormat("#,##0");

    private final JLabel structure = valueLabel();
    private final JLabel document = valueLabel();
    private final JLabel tokens = valueLabel();
    private final JLabel uniqueWords = valueLabel();
    private final JLabel nodes = valueLabel();
    private final JLabel prefix = valueLabel();
    private final JLabel suggestions = valueLabel();
    private final JLabel buildTime = valueLabel();
    private final JLabel lookupTime = valueLabel();
    private final JLabel buildComparisons = valueLabel();
    private final JLabel lookupComparisons = valueLabel();
    private final JLabel visits = valueLabel();
    private final JLabel buildComplexity = valueLabel();
    private final JLabel lookupComplexity = valueLabel();
    private final JLabel space = valueLabel();
    private Runnable onClose;

    public AutocompleteAnalyticsPanel() {
        super(new BorderLayout(6, 6));
        setOpaque(true);
        setBackground(new Color(25, 25, 25, 238));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(125, 125, 125)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JLabel title = new JLabel("AUTOCOMPLETE STATS");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 11f));

        JButton close = new JButton("×");
        close.setToolTipText("Close autocomplete analytics");
        close.setFocusable(false);
        close.setForeground(Color.WHITE);
        close.setFont(close.getFont().deriveFont(Font.BOLD, 14f));
        close.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 2));
        close.setContentAreaFilled(false);
        close.addActionListener(e -> {
            if (onClose != null) onClose.run();
            else setVisible(false);
        });

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.CENTER);
        header.add(close, BorderLayout.EAST);

        JPanel rows = new JPanel(new java.awt.GridLayout(0, 2, 10, 3));
        rows.setOpaque(false);
        addRow(rows, "Structure", structure);
        addRow(rows, "Document", document);
        addRow(rows, "Document tokens", tokens);
        addRow(rows, "Unique words", uniqueWords);
        addRow(rows, "Tree nodes", nodes);
        addRow(rows, "Prefix length", prefix);
        addRow(rows, "Suggestions shown", suggestions);
        addRow(rows, "Index build", buildTime);
        addRow(rows, "Prefix lookup", lookupTime);
        addRow(rows, "Build char comparisons", buildComparisons);
        addRow(rows, "Lookup char comparisons", lookupComparisons);
        addRow(rows, "Lookup node visits", visits);
        addRow(rows, "Build complexity", buildComplexity);
        addRow(rows, "Lookup complexity", lookupComplexity);
        addRow(rows, "Auxiliary space", space);

        add(header, BorderLayout.NORTH);
        add(rows, BorderLayout.CENTER);
        setToolTipText("C = indexed characters; P = prefix length; V = unique words; "
                + "R = visited prefix-subtree nodes; K = matching words; "
                + "shared ranking adds O(K log K) to lookup time. "
                + "Trie/TST nodes store characters; AVL nodes store whole words.");
    }

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public void updateMetrics(RecommendationResult result, int visibleSuggestions) {
        structure.setText(result.structureName());
        document.setText(NUMBER.format(result.documentCharacters()) + " chars");
        tokens.setText(NUMBER.format(result.documentTokens()));
        uniqueWords.setText(NUMBER.format(result.uniqueWords()));
        nodes.setText(NUMBER.format(result.nodeCount()));
        prefix.setText(result.prefixLength() + " chars");
        suggestions.setText(NUMBER.format(visibleSuggestions));
        buildTime.setText(formatDuration(result.buildTimeNanos()));
        lookupTime.setText(formatDuration(result.lookupTimeNanos()));
        buildComparisons.setText(NUMBER.format(result.buildCharacterComparisons()));
        lookupComparisons.setText(NUMBER.format(result.lookupCharacterComparisons()));
        visits.setText(NUMBER.format(result.lookupNodeVisits()));
        buildComplexity.setText(result.buildComplexity());
        lookupComplexity.setText(result.lookupComplexity());
        space.setText(result.auxiliarySpace());
        revalidate();
        repaint();
    }

    private static JLabel valueLabel() {
        JLabel label = new JLabel("-");
        label.setForeground(Color.WHITE);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 9.5f));
        return label;
    }

    private void addRow(JPanel rows, String label, JLabel value) {
        JLabel name = new JLabel(label);
        name.setForeground(new Color(205, 205, 205));
        name.setFont(name.getFont().deriveFont(9.5f));
        rows.add(name);
        rows.add(value);
    }

    private String formatDuration(long nanos) {
        if (nanos < 1_000) return nanos + " ns";
        if (nanos < 1_000_000) return String.format("%.2f µs", nanos / 1_000.0);
        return String.format("%.2f ms", nanos / 1_000_000.0);
    }
}
