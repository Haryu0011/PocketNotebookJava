package gradle_noteapp.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import gradle_noteapp.autocomplete.RecommendationEngine;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/** Configuration for text-search algorithms and autocomplete tree structures. */
public class ConfigDialog extends JDialog {
    private static final String[] SEARCH_IDS = {"naive", "kmp", "boyer-moore"};
    private static final String[] SEARCH_LABELS = {
            "Naive Search", "Knuth-Morris-Pratt (KMP)",
            "Boyer-Moore (Bad Character)"
    };
    private static final String[] AUTOCOMPLETE_IDS = {"trie", "tst", "avl"};
    private static final String[] AUTOCOMPLETE_LABELS = {
            "Trie (TreeMap children)", "Ternary Search Tree (TST)",
            "AVL Tree (ordered words)"
    };

    private final JComboBox<String> searchCombo = new JComboBox<>(SEARCH_LABELS);
    private final JComboBox<String> autocompleteCombo =
            new JComboBox<>(AUTOCOMPLETE_LABELS);
    private final JCheckBox searchAnalyticsCheckBox =
            new JCheckBox("Enable search stats for nerds");
    private final JCheckBox autocompleteAnalyticsCheckBox =
            new JCheckBox("Enable autocomplete stats for nerds");

    private boolean applied;
    private String selectedAlgorithmId;
    private String selectedAutocompleteId;
    private boolean searchAnalyticsEnabled;
    private boolean autocompleteAnalyticsEnabled;

    public ConfigDialog(Window owner, String currentAlgorithmId,
                       boolean searchAnalyticsEnabled,
                       String currentAutocompleteId,
                       boolean autocompleteAnalyticsEnabled) {
        super(owner, "Configuration", Dialog.ModalityType.APPLICATION_MODAL);
        this.selectedAlgorithmId = currentAlgorithmId;
        this.selectedAutocompleteId = RecommendationEngine.normalizeId(currentAutocompleteId);
        this.searchAnalyticsEnabled = searchAnalyticsEnabled;
        this.autocompleteAnalyticsEnabled = autocompleteAnalyticsEnabled;

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JPanel settings = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0;
        settings.add(new JLabel("Search algorithm:"), c);
        c.gridx = 1;
        c.weightx = 1;
        searchCombo.setSelectedIndex(indexOf(SEARCH_IDS, currentAlgorithmId));
        settings.add(searchCombo, c);

        c.gridx = 1;
        c.gridy = 1;
        searchAnalyticsCheckBox.setSelected(searchAnalyticsEnabled);
        settings.add(searchAnalyticsCheckBox, c);

        c.gridx = 0;
        c.gridy = 2;
        c.weightx = 0;
        settings.add(new JLabel("Autocomplete structure:"), c);
        c.gridx = 1;
        c.weightx = 1;
        autocompleteCombo.setSelectedIndex(
                indexOf(AUTOCOMPLETE_IDS, selectedAutocompleteId));
        settings.add(autocompleteCombo, c);

        c.gridx = 1;
        c.gridy = 3;
        autocompleteAnalyticsCheckBox.setSelected(autocompleteAnalyticsEnabled);
        settings.add(autocompleteAnalyticsCheckBox, c);

        // JLabel note = new JLabel(
        //         "<html>Search selection applies to Search, Replace and Replace All."
        //         + "<br>Autocomplete selection applies to document word recommendations."
        //         + "<br>Each analytics overlay reports measurements for its own engine.</html>");
        // note.setFont(note.getFont().deriveFont(11f));
        // note.setForeground(new java.awt.Color(105, 105, 105));
        // c.gridx = 0;
        // c.gridy = 4;
        // c.gridwidth = 2;
        // settings.add(note, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancel = new JButton("Cancel");
        JButton apply = new JButton("Apply");
        cancel.addActionListener(e -> dispose());
        apply.addActionListener(e -> applyChanges());
        buttons.add(cancel);
        buttons.add(apply);

        content.add(settings, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(apply);
        setPreferredSize(new Dimension(590, 300));
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private int indexOf(String[] ids, String id) {
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(id)) return i;
        }
        return 0;
    }

    private void applyChanges() {
        selectedAlgorithmId = SEARCH_IDS[searchCombo.getSelectedIndex()];
        selectedAutocompleteId = AUTOCOMPLETE_IDS[autocompleteCombo.getSelectedIndex()];
        searchAnalyticsEnabled = searchAnalyticsCheckBox.isSelected();
        autocompleteAnalyticsEnabled = autocompleteAnalyticsCheckBox.isSelected();
        applied = true;
        dispose();
    }

    public boolean isApplied() { return applied; }
    public String getSelectedAlgorithmId() { return selectedAlgorithmId; }
    public String getSelectedAutocompleteId() { return selectedAutocompleteId; }
    public boolean isSearchAnalyticsEnabled() { return searchAnalyticsEnabled; }
    public boolean isAutocompleteAnalyticsEnabled() { return autocompleteAnalyticsEnabled; }
}
