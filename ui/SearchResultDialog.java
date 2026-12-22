package gradle_noteapp.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;

public class SearchResultDialog extends JDialog {
    public SearchResultDialog(Window owner, String title, String heading,
                              int matchCount, int documentWordCount, boolean replacement) {
        super(owner, title, Dialog.ModalityType.APPLICATION_MODAL);

        boolean notFound = matchCount == 0;
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(notFound
                        ? new java.awt.Color(205, 55, 55)
                        : new java.awt.Color(190, 195, 205), notFound ? 2 : 1),
                BorderFactory.createEmptyBorder(18, 20, 16, 20)));

        JLabel titleLabel = new JLabel(heading, SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(java.awt.Font.BOLD, 16f));

        String firstLabel = replacement ? "Replacements made: " : "Matching occurrences: ";
        JLabel matches = new JLabel(firstLabel + matchCount, SwingConstants.CENTER);
        matches.setFont(matches.getFont().deriveFont(14f));

        JLabel words = new JLabel("Total words in document: " + documentWordCount,
                SwingConstants.CENTER);

        JPanel details = new JPanel(new java.awt.GridLayout(3, 1, 4, 8));
        details.add(titleLabel);
        details.add(matches);
        details.add(words);
        content.add(details, BorderLayout.CENTER);

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(close);
        content.add(actions, BorderLayout.SOUTH);

        setContentPane(content);
        getRootPane().setDefaultButton(close);
        pack();
        setMinimumSize(new java.awt.Dimension(330, getHeight()));
        setLocationRelativeTo(owner);
    }
}
