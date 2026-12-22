package gradle_noteapp.ui;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JPopupMenu;
import javax.swing.ListSelectionModel;

import gradle_noteapp.autocomplete.AutocompleteSuggestion;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

/** Small, non-modal popup for selecting a document word recommendation. */
public final class RecommendationPopup {
    private final JPopupMenu popup = new JPopupMenu();
    private final DefaultListModel<AutocompleteSuggestion> model = new DefaultListModel<>();
    private final JList<AutocompleteSuggestion> list = new JList<>(model);
    private Consumer<String> selectionHandler = ignored -> {};

    public RecommendationPopup() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Recommendations"));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setVisibleRowCount(6);
        list.setFont(list.getFont().deriveFont(Font.PLAIN, 13f));
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> source, Object value,
                    int index, boolean selected, boolean focus) {
                AutocompleteSuggestion suggestion = (AutocompleteSuggestion) value;
                String label = suggestion.word() + "   (" + suggestion.frequency() + ")";
                return super.getListCellRendererComponent(source, label, index, selected, focus);
            }
        });

        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 1) acceptSelection();
            }
        });

        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(250, 155));
        popup.setFocusable(false);
        popup.add(panel);

        // Popup is intentionally non-modal. Keyboard bindings are installed on
        // the editor's root pane by MainFrame so focus remains in the document.
    }

    public void show(Component invoker, Point location, List<AutocompleteSuggestion> suggestions,
                     Consumer<String> onSelect) {
        model.clear();
        for (AutocompleteSuggestion suggestion : suggestions) model.addElement(suggestion);
        if (model.isEmpty()) return;

        selectionHandler = onSelect;
        list.setSelectedIndex(0);
        popup.show(invoker, location.x, location.y);
    }

    public void moveSelection(int delta) {
        if (!popup.isVisible() || model.isEmpty()) return;
        int next = Math.max(0, Math.min(model.size() - 1, list.getSelectedIndex() + delta));
        list.setSelectedIndex(next);
        list.ensureIndexIsVisible(next);
    }

    public void acceptSelection() {
        if (!popup.isVisible() || list.getSelectedValue() == null) return;
        String selected = list.getSelectedValue().word();
        popup.setVisible(false);
        selectionHandler.accept(selected);
    }

    public void hide() {
        popup.setVisible(false);
    }

    public boolean isVisible() {
        return popup.isVisible();
    }
}
