package gradle_noteapp.ui;

import javax.swing.*;
import java.awt.*;

public class KeyboardShortcutsDialog extends JDialog {

        public KeyboardShortcutsDialog(Window owner) {
                super(owner, "Keyboard Shortcuts",
                                Dialog.ModalityType.APPLICATION_MODAL);

                setDefaultCloseOperation(DISPOSE_ON_CLOSE);
                setSize(900, 650);
                setMinimumSize(new Dimension(750, 500));
                setLocationRelativeTo(owner);

                JPanel content = new JPanel(new BorderLayout(15, 15));
                content.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

                JLabel heading = new JLabel("Keyboard shortcuts");
                heading.setFont(new Font("SansSerif", Font.BOLD, 25));
                content.add(heading, BorderLayout.NORTH);

                JPanel columns = new JPanel(new GridLayout(1, 2, 25, 0));

                JPanel left = new JPanel();
                left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

                JPanel right = new JPanel();
                right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

                addSection(left, "FILES", new String[][] {
                                { "Open file", "Ctrl + O" },
                                { "Save file", "Ctrl + S" },
                                { "Save As", "Ctrl + Shift + S" }
                });

                addSection(left, "EDITING", new String[][] {
                                { "Undo", "Ctrl + Z" },
                                { "Redo", "Ctrl + Y" }
                });

                addSection(left, "SEARCH", new String[][] {
                                { "Focus Find field", "Ctrl + F" },
                                { "Search", "Enter" },
                                { "Focus Replace field", "Ctrl + H" },
                                { "Replace All", "Ctrl + Enter" },
                                { "Autocomplete recommendations", "Ctrl + Space" }
                });

                addSection(right, "DOCUMENT", new String[][] {
                                { "Move cursor", "Arrow keys" },
                                { "Select all text", "Ctrl + A" },
                                { "Copy", "Ctrl + C" },
                                { "Cut", "Ctrl + X" },
                                { "Paste", "Ctrl + V" }
                });

                addSection(right, "WINDOW", new String[][] {
                                {"Open keyboard shortcuts", "Ctrl + Shift + K"},
                                { "Close current window", "Alt + F4" }
                });

                columns.add(left);
                columns.add(right);

                content.add(new JScrollPane(columns), BorderLayout.CENTER);

                JButton close = new JButton("Close");
                close.addActionListener(e -> dispose());

                JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                footer.add(close);

                content.add(footer, BorderLayout.SOUTH);

                setContentPane(content);
                getRootPane().setDefaultButton(close);
        }

        private void addSection(JPanel parent, String title,
                        String[][] shortcuts) {

                JPanel section = new JPanel();
                section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
                section.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

                JLabel heading = new JLabel(title);
                heading.setFont(new Font("SansSerif", Font.BOLD, 17));
                heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

                section.add(heading);
                section.add(new JSeparator());
                section.add(Box.createVerticalStrut(8));

                for (String[] shortcut : shortcuts) {
                        JPanel row = new JPanel(new BorderLayout(10, 5));

                        row.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 20));
                        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
                        row.setAlignmentX(Component.LEFT_ALIGNMENT);

                        JLabel action = new JLabel(shortcut[0]);
                        action.setForeground(Color.GRAY);

                        JLabel key = new JLabel(shortcut[1]);
                        key.setFont(new Font("Monospaced", Font.BOLD, 12));
                        key.setHorizontalAlignment(SwingConstants.RIGHT);
                        key.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

                        row.add(action, BorderLayout.CENTER);
                        row.add(key, BorderLayout.EAST);

                        section.add(row);
                        section.add(new JSeparator());
                }

                parent.add(section);
        }
}