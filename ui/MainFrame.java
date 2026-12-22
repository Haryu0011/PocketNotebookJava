package gradle_noteapp.ui;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.undo.UndoManager;

import gradle_noteapp.autocomplete.AutocompleteSuggestion;
import gradle_noteapp.autocomplete.RecommendationEngine;
import gradle_noteapp.autocomplete.RecommendationResult;
import gradle_noteapp.autocomplete.RecommendationSession;
import gradle_noteapp.io.FileManager;
import gradle_noteapp.search.BoyerMooreSearch;
import gradle_noteapp.search.KMPSearch;
import gradle_noteapp.search.NaiveSearch;
import gradle_noteapp.search.ReplaceEngine;
import gradle_noteapp.search.SearchAlgorithm;
import gradle_noteapp.search.SearchResult;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class MainFrame extends JFrame {
    private final JTextArea editor = new JTextArea();
    private final JTextField findField = new JTextField(22);
    private final JTextField replaceField = new JTextField(22);
    private final JCheckBox matchCaseBox = new JCheckBox("Match Case");
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel wordCountLabel = new JLabel("Total words: 0");
    private final UndoManager undoManager = new UndoManager();
    private final Color defaultStatusColor = statusLabel.getForeground();
    private JButton undoButton;
    private JButton redoButton;
    private JMenuItem undoMenuItem;
    private JMenuItem redoMenuItem;
    private JPanel findReplaceBar;
    private JButton searchToggleButton;

    // Search configuration. KMP remains the initial default.
    private String selectedAlgorithmId = "kmp";
    private boolean analyticsEnabled = true;
    private boolean analyticsDismissed;
    private final AnalyticsPanel analyticsPanel = new AnalyticsPanel();
    private SearchResult latestSearchResult;

    // Autocomplete structure selection and its separate analytics overlay.
    private String selectedAutocompleteStructureId = "trie";
    private boolean autocompleteAnalyticsEnabled = true;
    private boolean autocompleteAnalyticsDismissed;
    private final AutocompleteAnalyticsPanel autocompleteAnalyticsPanel = new AutocompleteAnalyticsPanel();
    private final RecommendationPopup recommendationPopup = new RecommendationPopup();

    private Path currentFile;
    private boolean modified;
    private boolean loadingDocument;

    private final Highlighter.HighlightPainter matchPainter = new DefaultHighlighter.DefaultHighlightPainter(
            new Color(255, 230, 120));

    public MainFrame() {
        super("Text Search Engine");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(760, 540));
        setSize(920, 680);
        setLocationRelativeTo(null);
        analyticsPanel.setOnClose(() -> {
            analyticsDismissed = true;
            analyticsPanel.setVisible(false);
        });
        autocompleteAnalyticsPanel.setOnClose(() -> {
            autocompleteAnalyticsDismissed = true;
            autocompleteAnalyticsPanel.setVisible(false);
        });

        editor.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        editor.setTabSize(4);

        // Swing records document edits in UndoManager (stack-like undo/redo history).
        editor.getDocument().addUndoableEditListener(e -> {
            undoManager.addEdit(e.getEdit());
            updateHistoryControls();
        });
        installUndoRedoKeyBindings();
        installGeneralKeyBindings();
        installKeyboardShortcutsDialogBinding();

        editor.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void changed() {
                if (!loadingDocument) {
                    modified = true;
                    updateTitle();
                    setStatus("Modified");
                }

                updateWordCount();
                // Index measurements describe the previous document version.
                autocompleteAnalyticsPanel.setVisible(false);
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                changed();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                changed();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                changed();
            }
        });

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                exitApplication();
            }
        });

        setJMenuBar(createMenuBar());
        add(createToolbar(), BorderLayout.NORTH);
        add(createEditorArea(), BorderLayout.CENTER);
        add(createSearchPanel(), BorderLayout.SOUTH);
        updateTitle();
    }

    private JLayeredPane createEditorArea() {
        JScrollPane scrollPane = new JScrollPane(editor);
        JLayeredPane layeredPane = new JLayeredPane() {
            @Override
            public void doLayout() {
                scrollPane.setBounds(0, 0, getWidth(), getHeight());
                int margin = 12;
                Dimension searchStatsSize = analyticsPanel.getPreferredSize();
                analyticsPanel.setBounds(
                        Math.max(margin, getWidth() - searchStatsSize.width - margin),
                        margin,
                        Math.min(searchStatsSize.width, Math.max(180, getWidth() - 2 * margin)),
                        searchStatsSize.height);

                // Dimension autocompleteStatsSize =
                // autocompleteAnalyticsPanel.getPreferredSize();
                // autocompleteAnalyticsPanel.setBounds(
                // margin, margin,
                // Math.min(autocompleteStatsSize.width,
                // Math.max(180, getWidth() - 2 * margin)),
                // autocompleteStatsSize.height);

                Dimension autocompleteStatsSize = autocompleteAnalyticsPanel.getPreferredSize();

                int autocompleteStatsWidth = Math.min(
                        autocompleteStatsSize.width,
                        Math.max(180, getWidth() - 2 * margin));

                autocompleteAnalyticsPanel.setBounds(
                        Math.max(margin,
                                getWidth() - autocompleteStatsWidth - margin),
                        margin,
                        autocompleteStatsWidth,
                        autocompleteStatsSize.height);
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(800, 500);
            }
        };
        layeredPane.add(scrollPane, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(analyticsPanel, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(autocompleteAnalyticsPanel, JLayeredPane.PALETTE_LAYER);
        analyticsPanel.setVisible(analyticsEnabled && latestSearchResult != null
                && !analyticsDismissed);
        autocompleteAnalyticsPanel.setVisible(false);
        return layeredPane;
    }

    private void updateAnalytics(SearchResult result, String document, String pattern) {
        latestSearchResult = result;
        analyticsDismissed = false;
        autocompleteAnalyticsPanel.setVisible(false);
        if (analyticsEnabled && result != null) {
            analyticsPanel.updateMetrics(result, document == null ? "" : document,
                    pattern == null ? "" : pattern);
            analyticsPanel.setVisible(true);
        } else {
            analyticsPanel.setVisible(false);
        }
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");

        JMenuItem open = new JMenuItem("Open...");
        open.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        open.addActionListener(e -> openFile());

        JMenuItem save = new JMenuItem("Save");
        save.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        save.addActionListener(e -> saveFile());

        JMenuItem saveAs = new JMenuItem("Save As...");
        saveAs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        saveAs.addActionListener(e -> saveFileAs());

        JMenu edit = new JMenu("Edit");
        undoMenuItem = new JMenuItem("Undo");
        undoMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        undoMenuItem.addActionListener(e -> undo());
        redoMenuItem = new JMenuItem("Redo");
        redoMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        redoMenuItem.addActionListener(e -> redo());
        edit.add(undoMenuItem);
        edit.add(redoMenuItem);

        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> exitApplication());

        file.add(open);
        file.add(save);
        file.add(saveAs);
        file.addSeparator();
        file.add(exit);
        bar.add(file);
        bar.add(edit);

        JMenu config = new JMenu("Config");
        JMenuItem searchSettings = new JMenuItem("Algorithms & Analytics...");
        searchSettings.addActionListener(e -> openConfigDialog());
        config.add(searchSettings);
        bar.add(config);

        JMenu help = new JMenu("Help");
        help.setToolTipText("Show a quick guide to using Text Search Engine");

        JMenuItem quickGuide = new JMenuItem("Quick Guide");
        quickGuide.addActionListener(e -> showHelp());
        help.add(quickGuide);

        help.addSeparator();
        JMenuItem keyboardShortcuts = new JMenuItem("Keyboard Shortcuts");
        keyboardShortcuts.addActionListener(e -> new KeyboardShortcutsDialog(this).setVisible(true));
        help.add(keyboardShortcuts);

        bar.add(help);

        updateHistoryControls();
        return bar;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
        JButton open = new JButton("Open");
        JButton save = new JButton("Save");
        JButton saveAs = new JButton("Save As");
        undoButton = new JButton("Undo");
        redoButton = new JButton("Redo");
        undoButton.setToolTipText("Undo (Ctrl+Z)");
        redoButton.setToolTipText("Redo (Ctrl+Y)");
        undoButton.addActionListener(e -> undo());
        redoButton.addActionListener(e -> redo());

        open.addActionListener(e -> openFile());
        save.addActionListener(e -> saveFile());
        saveAs.addActionListener(e -> saveFileAs());

        toolbar.add(open);
        toolbar.add(save);
        toolbar.add(saveAs);
        toolbar.add(new javax.swing.JSeparator(javax.swing.SwingConstants.VERTICAL));
        toolbar.add(undoButton);
        toolbar.add(redoButton);
        updateHistoryControls();
        return toolbar;
    }

    private JPanel createSearchPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 210)));

        findReplaceBar = new JPanel(new BorderLayout(8, 6));
        findReplaceBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 225, 225)),
                BorderFactory.createEmptyBorder(4, 10, 6, 10)));

        JPanel fields = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.insets = new java.awt.Insets(3, 4, 3, 4);
        c.anchor = java.awt.GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        fields.add(new JLabel("Find:"), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        fields.add(findField, c);

        c.gridx = 0;
        c.gridy = 1;
        c.weightx = 0;
        c.fill = java.awt.GridBagConstraints.NONE;
        fields.add(new JLabel("Replace:"), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = java.awt.GridBagConstraints.HORIZONTAL;
        fields.add(replaceField, c);

        c.gridx = 1;
        c.gridy = 2;
        c.weightx = 0;
        c.fill = java.awt.GridBagConstraints.NONE;
        fields.add(matchCaseBox, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton search = new JButton("Search");
        JButton replace = new JButton("Replace");
        JButton replaceAll = new JButton("Replace All");
        JButton clearSearch = new JButton("Clear");
        clearSearch.setToolTipText("Clear the Find query and current search results");

        search.addActionListener(e -> search());
        replace.addActionListener(e -> replaceFirst());
        replaceAll.addActionListener(e -> replaceAll());
        clearSearch.addActionListener(e -> resetSearch());

        findField.addActionListener(e -> search());

        buttons.add(search);
        buttons.add(replace);
        buttons.add(replaceAll);
        buttons.add(clearSearch);

        JPanel buttonWrapper = new JPanel(new BorderLayout());
        buttonWrapper.add(buttons, BorderLayout.NORTH);

        findReplaceBar.add(fields, BorderLayout.CENTER);
        findReplaceBar.add(buttonWrapper, BorderLayout.EAST);
        findReplaceBar.setVisible(true);

        searchToggleButton = new JButton("v");
        searchToggleButton.setMargin(new java.awt.Insets(0, 12, 0, 12));
        searchToggleButton.setFocusable(false);
        searchToggleButton.setToolTipText("Hide Find/Replace bar (Esc)");
        searchToggleButton.addActionListener(e -> {
            boolean show = !findReplaceBar.isVisible();
            setFindReplaceBarVisible(show);
            if (show) {
                findField.requestFocusInWindow();
                findField.selectAll();
            } else {
                editor.requestFocusInWindow();
            }
        });

        JPanel toggleBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        toggleBar.add(searchToggleButton);

        JPanel statusBar = new JPanel(new BorderLayout(8, 0));
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JPanel information = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        information.add(wordCountLabel);
        information.add(statusLabel);
        statusBar.add(information, BorderLayout.EAST);

        outer.add(toggleBar, BorderLayout.NORTH);
        outer.add(findReplaceBar, BorderLayout.CENTER);
        outer.add(statusBar, BorderLayout.SOUTH);
        return outer;
    }

    private void setFindReplaceBarVisible(boolean visible) {
        if (findReplaceBar == null) {
            return;
        }
        findReplaceBar.setVisible(visible);
        if (searchToggleButton != null) {
            searchToggleButton.setText(visible ? "v" : "^");
            searchToggleButton.setToolTipText(
                    visible ? "Hide Find/Replace bar (Esc)" : "Show Find/Replace bar (Ctrl+F)");
        }
        revalidate();
        repaint();
    }

    private void installUndoRedoKeyBindings() {
        editor.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo");
        editor.getActionMap().put("undo", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                undo();
            }
        });
        editor.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), "redo");
        editor.getActionMap().put("redo", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                redo();
            }
        });
    }

    private void undo() {
        if (undoManager.canUndo()) {
            undoManager.undo();
            clearSearchHighlights();
            statusLabel.setText("Undo");
        }
        updateHistoryControls();
    }

    private void redo() {
        if (undoManager.canRedo()) {
            undoManager.redo();
            clearSearchHighlights();
            statusLabel.setText("Redo");
        }
        updateHistoryControls();
    }

    private void updateHistoryControls() {
        boolean canUndo = undoManager.canUndo();
        boolean canRedo = undoManager.canRedo();
        if (undoButton != null)
            undoButton.setEnabled(canUndo);
        if (redoButton != null)
            redoButton.setEnabled(canRedo);
        if (undoMenuItem != null)
            undoMenuItem.setEnabled(canUndo);
        if (redoMenuItem != null)
            redoMenuItem.setEnabled(canRedo);
    }

    private SearchAlgorithm getSelectedSearchAlgorithm() {
        return switch (selectedAlgorithmId) {
            case "naive" -> new NaiveSearch();
            case "boyer-moore" -> new BoyerMooreSearch();
            case "kmp" -> new KMPSearch();
            default -> new KMPSearch();
        };
    }

    private void openConfigDialog() {
        boolean searchAnalyticsWasVisible = analyticsPanel.isVisible();
        ConfigDialog dialog = new ConfigDialog(
                this, selectedAlgorithmId, analyticsEnabled,
                selectedAutocompleteStructureId, autocompleteAnalyticsEnabled);
        dialog.setVisible(true);

        if (dialog.isApplied()) {
            selectedAlgorithmId = dialog.getSelectedAlgorithmId();
            analyticsEnabled = dialog.isSearchAnalyticsEnabled();
            selectedAutocompleteStructureId = dialog.getSelectedAutocompleteId();
            autocompleteAnalyticsEnabled = dialog.isAutocompleteAnalyticsEnabled();

            // analyticsPanel.setVisible(analyticsEnabled && latestSearchResult != null
            // && !analyticsDismissed);
            // if (analyticsEnabled && latestSearchResult != null) {
            // analyticsPanel.updateMetrics(latestSearchResult,
            // editor.getText(), findField.getText());
            // }
            analyticsPanel.setVisible(searchAnalyticsWasVisible
                    && analyticsEnabled
                    && latestSearchResult != null
                    && !analyticsDismissed);

            if (analyticsPanel.isVisible()) {
                analyticsPanel.updateMetrics(latestSearchResult,
                        editor.getText(), findField.getText());
            }

            // A structure change takes effect on the next Ctrl+Space request.
            recommendationPopup.hide();
            autocompleteAnalyticsPanel.setVisible(false);
            revalidate();
            repaint();
            setStatus("Configuration applied: search "
                    + getSelectedSearchAlgorithm().getName()
                    + ", autocomplete " + selectedAutocompleteStructureId);
        }
    }

    private void openFile() {
        if (!confirmDiscardChanges())
            return;

        JFileChooser chooser = FileManager.createTextFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        Path selected = chooser.getSelectedFile().toPath();
        if (!FileManager.hasTxtExtension(selected)) {
            JOptionPane.showMessageDialog(this, "Please select a .txt file.",
                    "Unsupported file", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String content = FileManager.read(selected);
            loadingDocument = true;
            editor.setText(content);
            editor.setCaretPosition(0);
            loadingDocument = false;
            updateWordCount();
            undoManager.discardAllEdits();
            updateHistoryControls();

            currentFile = selected;
            modified = false;
            clearSearchHighlights();
            statusLabel.setText("Loaded: " + selected.getFileName());
            updateTitle();
        } catch (IOException ex) {
            loadingDocument = false;
            showError("Could not open the file: " + ex.getMessage());
        }
    }

    private void saveFile() {
        if (currentFile == null) {
            saveFileAs();
            return;
        }
        writeTo(currentFile);
    }

    private void saveFileAs() {
        JFileChooser chooser = FileManager.createTextFileChooser();
        if (currentFile != null)
            chooser.setSelectedFile(currentFile.toFile());
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        Path destination = FileManager.ensureTxtExtension(chooser.getSelectedFile().toPath());
        if (java.nio.file.Files.exists(destination)) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "The file already exists. Overwrite it?", "Confirm overwrite",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION)
                return;
        }

        writeTo(destination);
    }

    private void writeTo(Path destination) {
        try {
            FileManager.write(destination, editor.getText());
            currentFile = destination;
            modified = false;
            setStatus("Saved: " + destination.getFileName());
            updateTitle();
        } catch (IOException ex) {
            showError("Could not save the file: " + ex.getMessage());
        }
    }

    private boolean confirmDiscardChanges() {
        if (!modified)
            return true;

        int choice = JOptionPane.showConfirmDialog(this,
                "You have unsaved changes. Save before continuing?",
                "Unsaved changes", JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
            return false;
        }
        if (choice == JOptionPane.YES_OPTION) {
            saveFile();
            return !modified;
        }
        return true;
    }

    private void exitApplication() {
        if (confirmDiscardChanges()) {
            dispose();
        }
    }

    // private void search() {
    // String pattern = findField.getText();
    // if (pattern.isEmpty()) {
    // JOptionPane.showMessageDialog(this, "Enter text to search for.",
    // "Search", JOptionPane.INFORMATION_MESSAGE);
    // findField.requestFocusInWindow();
    // return;
    // }

    // String text = editor.getText();
    // List<Integer> matches = SearchEngine.findAll(text, pattern,
    // matchCaseBox.isSelected());
    // highlightMatches(matches, pattern.length());

    // // showResultDialog("Search Results",
    // // matches.isEmpty() ? "No matches found" : "Search completed",
    // // matches.size(), Statistics.countWords(text), false);

    // if (!matches.isEmpty()) {
    // editor.setCaretPosition(matches.get(0));
    // }
    // statusLabel.setText(matches.size() + " matching occurrence(s)");
    // }

    private void resetSearch() {
        findField.setText("");
        clearSearchHighlights();
        latestSearchResult = null;
        analyticsDismissed = false;
        analyticsPanel.setVisible(false);
        recommendationPopup.hide();
        setStatus("Search cleared");
        findField.requestFocusInWindow();
    }

    private void search() {
        String pattern = findField.getText();

        if (pattern.isEmpty()) {
            setStatus("Enter text to search for");
            findField.requestFocusInWindow();
            return;
        }

        String text = editor.getText();
        SearchResult result = getSelectedSearchAlgorithm().search(
                text, pattern, matchCaseBox.isSelected());
        updateAnalytics(result, text, pattern);
        List<Integer> matches = result.positions();

        highlightMatches(matches, pattern.length());

        if (!matches.isEmpty()) {
            editor.setCaretPosition(matches.get(0));
            setStatus(matches.size() + " matching occurrence(s) using "
                    + result.algorithmName());
        } else {
            setStatus("No matches found");
        }
    }

    private void replaceFirst() {
        String pattern = findField.getText();
        if (pattern.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter text to search for.",
                    "Replace", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String before = editor.getText();
        SearchResult searchMetrics = getSelectedSearchAlgorithm().search(
                before, pattern, matchCaseBox.isSelected());
        updateAnalytics(searchMetrics, before, pattern);
        ReplaceEngine.ReplaceResult result = ReplaceEngine.replaceFirst(
                before, pattern, replaceField.getText(), searchMetrics);

        if (result.replacements() > 0) {
            editor.setText(result.text());
            modified = true;
            updateTitle();
        }
        clearSearchHighlights();
        // showResultDialog("Replace Result",
        // result.replacements() == 0 ? "No matches found" : "Replacement completed",
        // result.replacements(), Statistics.countWords(result.text()), true);
        statusLabel.setText(result.replacements() + " replacement(s)");
    }

    private void replaceAll() {
        String pattern = findField.getText();
        if (pattern.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter text to search for.",
                    "Replace All", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String before = editor.getText();
        SearchResult searchMetrics = getSelectedSearchAlgorithm().search(
                before, pattern, matchCaseBox.isSelected());
        updateAnalytics(searchMetrics, before, pattern);
        ReplaceEngine.ReplaceResult result = ReplaceEngine.replaceAll(
                before, pattern, replaceField.getText(), searchMetrics);

        if (result.replacements() > 0) {
            editor.setText(result.text());
            modified = true;
            updateTitle();
        }
        clearSearchHighlights();
        // showResultDialog("Replace All Results",
        // result.replacements() == 0 ? "No matches found" : "Replace All completed",
        // result.replacements(), Statistics.countWords(result.text()), true);
        statusLabel.setText(result.replacements() + " replacement(s)");
    }

    private void highlightMatches(List<Integer> matches, int length) {
        clearSearchHighlights();
        Highlighter highlighter = editor.getHighlighter();
        for (int position : matches) {
            try {
                highlighter.addHighlight(position, position + length, matchPainter);
            } catch (BadLocationException ignored) {
                // Ignore a stale position if the document changes unexpectedly.
            }
        }
    }

    private void clearSearchHighlights() {
        editor.getHighlighter().removeAllHighlights();
    }

    private void showResultDialog(String title, String heading, int count,
            int wordCount, boolean replacement) {
        SearchResultDialog dialog = new SearchResultDialog(
                this, title, heading, count, wordCount, replacement);
        dialog.setVisible(true);
    }

    private void showHelp() {
        String helpText = """
                TEXT SEARCH ENGINE — QUICK HELP
                =================================

                FILES
                • Open: choose a .txt file to load into the editor.
                • Save: save changes to the currently open file.
                • Save As: save the document to a new .txt file.
                • You can type, edit, paste and delete text directly in the editor.
                • An asterisk (*) in the title means there are unsaved changes.

                SEARCH
                • Enter the text you want to find in the Find field.
                • Click Search (or press Enter in the Find field).
                • Every matching occurrence is highlighted.
                • Search works on parts of words too. For example, searching
                  "ing" can match "running", "interesting" and "programming".
                • Match Case checked: uppercase and lowercase must match.
                  Unchecked: search ignores letter case.
                • The results window shows the number of matches and the
                  total word count of the entire document.

                REPLACE
                • Enter the replacement text in the Replace field.
                • Replace changes the first matching occurrence.
                • Replace All changes every non-overlapping occurrence.
                • The result window shows how many replacements were made
                  and the updated total word count.
                • If no match is found, the result window has a red border.

                RECOMMENDATIONS
                • Type the beginning of a word that appears in the document.
                • Press Ctrl+Space to see matching word suggestions.
                • Use Up/Down to navigate, Enter to insert, and Escape to close.
                • Choose Trie, Ternary Search Tree or AVL Tree in Config.
                • Suggestions come only from the current document and are
                  ranked by frequency, then alphabetically.

                UNDO / REDO
                • Undo reverses the most recent text edit; Redo restores it.
                • Keyboard shortcuts: Ctrl+Z (Undo), Ctrl+Y (Redo).
                • Undo history is cleared when you open another file.

                WORD COUNT
                • Words are counted as groups of text separated by spaces,
                  tabs or line breaks. Punctuation stays attached to a word.

                TIP: Save your work regularly with Ctrl+S.
                """;

        JTextArea helpArea = new JTextArea(helpText);
        helpArea.setEditable(false);
        helpArea.setFocusable(true);
        helpArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        helpArea.setLineWrap(true);
        helpArea.setWrapStyleWord(true);
        helpArea.setCaretPosition(0);
        helpArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JScrollPane scrollPane = new JScrollPane(helpArea);
        scrollPane.setPreferredSize(new Dimension(620, 510));
        JOptionPane.showMessageDialog(this, scrollPane, "Text Search Engine — Help",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void updateTitle() {
        String name = currentFile == null ? "Untitled" : currentFile.getFileName().toString();
        setTitle((modified ? "*" : "") + name + " - Text Search Engine");
    }

    private void updateWordCount() {
        int count = Statistics.countWords(editor.getText());
        wordCountLabel.setText("Total words: " + count);
    }

    private void setStatus(String text) {
        if ("No matches found".equals(text)) {
            statusLabel.setForeground(Color.RED);
        } else {
            statusLabel.setForeground(defaultStatusColor);
        }
        statusLabel.setText(text);
    }

    private void installGeneralKeyBindings() {

        InputMap input = getRootPane().getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        ActionMap actions = getRootPane().getActionMap();

        // Ctrl + F: Focus Find field
        input.put(KeyStroke.getKeyStroke(
                KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "focusFind");

        actions.put("focusFind", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                setFindReplaceBarVisible(true);
                findField.requestFocusInWindow();
                findField.selectAll();
            }
        });

        // Ctrl + H: Focus Replace field
        input.put(KeyStroke.getKeyStroke(
                KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK), "focusReplace");

        actions.put("focusReplace", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                setFindReplaceBarVisible(true);
                replaceField.requestFocusInWindow();
                replaceField.selectAll();
            }
        });

        // Ctrl + Enter: Replace All
        input.put(KeyStroke.getKeyStroke(
                KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK), "replaceAll");

        actions.put("replaceAll", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                replaceAll();
            }
        });

        // Ctrl + Space: show document-aware autocomplete recommendations.
        input.put(KeyStroke.getKeyStroke(
                KeyEvent.VK_SPACE, InputEvent.CTRL_DOWN_MASK), "showRecommendations");
        actions.put("showRecommendations", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showRecommendations();
            }
        });

        // Navigate the non-modal recommendation popup without moving editor focus.
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "recommendationDown");
        actions.put("recommendationDown", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (recommendationPopup.isVisible())
                    recommendationPopup.moveSelection(1);
                else
                    editor.getActionMap().get("caret-down").actionPerformed(e);
            }
        });
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "recommendationUp");
        actions.put("recommendationUp", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (recommendationPopup.isVisible())
                    recommendationPopup.moveSelection(-1);
                else
                    editor.getActionMap().get("caret-up").actionPerformed(e);
            }
        });
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "recommendationAccept");
        actions.put("recommendationAccept", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (recommendationPopup.isVisible())
                    recommendationPopup.acceptSelection();
                else
                    editor.getActionMap().get("insert-break").actionPerformed(e);
            }
        });
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "recommendationEscape");
        actions.put("recommendationEscape", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (recommendationPopup.isVisible()) {
                    recommendationPopup.hide();
                } else if (findReplaceBar != null && findReplaceBar.isVisible()) {
                    setFindReplaceBarVisible(false);
                    editor.requestFocusInWindow();
                }
                // Leave normal Escape handling unchanged when both are closed.
            }
        });
    }

    private void showRecommendations() {
        analyticsPanel.setVisible(false);

        int caret = editor.getCaretPosition();

        String document = editor.getText();
        int start = caret;

        while (start > 0) {
            int cp = document.codePointBefore(start);
            if (!Character.isLetterOrDigit(cp) && cp != '_' && cp != '-'
                    && cp != '\'' && cp != '’') {
                break;
            }
            start -= Character.charCount(cp);
        }

        final int prefixStart = start;
        String prefix = document.substring(prefixStart, caret).trim();
        if (prefix.isEmpty()) {
            recommendationPopup.hide();
            autocompleteAnalyticsPanel.setVisible(false);
            setStatus("Type a word prefix first, then press Ctrl+Space");
            return;
        }

        RecommendationSession session = RecommendationEngine.buildIndex(
                document, selectedAutocompleteStructureId);
        RecommendationResult result = session.recommend(prefix, 8);

        // Keep the current token out of its own suggestion list.
        List<AutocompleteSuggestion> suggestions = result.suggestions().stream()
                .filter(s -> !s.word().equalsIgnoreCase(prefix))
                .toList();

        autocompleteAnalyticsDismissed = false;
        if (autocompleteAnalyticsEnabled) {
            autocompleteAnalyticsPanel.updateMetrics(result, suggestions.size());
            autocompleteAnalyticsPanel.setVisible(true);
        } else {
            autocompleteAnalyticsPanel.setVisible(false);
        }

        if (suggestions.isEmpty()) {
            recommendationPopup.hide();
            setStatus("No recommendations for: " + prefix);
            return;
        }

        try {
            Rectangle caretBounds = editor.modelToView2D(caret).getBounds();
            Point popupPoint = new Point(
                    caretBounds.x, caretBounds.y + caretBounds.height);
            recommendationPopup.show(editor, popupPoint, suggestions, word -> {
                editor.replaceRange(word, prefixStart, editor.getCaretPosition());
                editor.requestFocusInWindow();
                setStatus("Inserted recommendation: " + word);
            });
            setStatus(suggestions.size() + " recommendation(s) using "
                    + result.structureName() + " for: " + prefix);
        } catch (Exception ex) {
            recommendationPopup.hide();
            setStatus("Could not position recommendation popup");
        }
    }

    // private void installKeyboardShortcutsDialogBinding() {

    // KeyStroke shortcut = KeyStroke.getKeyStroke(
    // KeyEvent.VK_SLASH,
    // InputEvent.SHIFT_DOWN_MASK);

    // getRootPane().getInputMap(
    // JComponent.WHEN_IN_FOCUSED_WINDOW).put(shortcut, "showKeyboardShortcuts");

    // getRootPane().getActionMap().put(
    // "showKeyboardShortcuts",
    // new AbstractAction() {
    // @Override
    // public void actionPerformed(
    // java.awt.event.ActionEvent e) {

    // new KeyboardShortcutsDialog(MainFrame.this)
    // .setVisible(true);
    // }
    // });
    // }

    private void installKeyboardShortcutsDialogBinding() {

        KeyStroke shortcut = KeyStroke.getKeyStroke(
                KeyEvent.VK_K,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK);

        getRootPane().getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW).put(shortcut, "showKeyboardShortcuts");

        getRootPane().getActionMap().put(
                "showKeyboardShortcuts",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(
                            java.awt.event.ActionEvent e) {

                        new KeyboardShortcutsDialog(MainFrame.this)
                                .setVisible(true);
                    }
                });
    }
}
