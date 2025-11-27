package edu.univ.erp.ui.common;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Centralized UI setup and shared styles.
 * Palette: primary #2F6FCE, background #F5F7FA, card #FFFFFF, headings #333333, body text #555555.
 */
public final class Ui {
    private Ui() {}

    public static final class Colors {
        private Colors() {}
        public static final Color BACKGROUND = new Color(0xF5F7FA);
        public static final Color CARD = Color.WHITE;
        public static final Color PRIMARY = new Color(0x2F6FCE);
        public static final Color PRIMARY_HOVER = new Color(0x3F7FDE);
        public static final Color PRIMARY_PRESSED = new Color(0x285FB3);
        public static final Color TEXT_HEADING = new Color(0x333333);
        public static final Color TEXT_BODY = new Color(0x555555);
        public static final Color TEXT_MUTED = new Color(0x717C8C);
        public static final Color BORDER_SOFT = new Color(0xE6E9EE);
        public static final Color BORDER_SUBTLE = new Color(0xD5DAE2);
        public static final Color TABLE_STRIPE = new Color(0xFBFCFE);
        public static final Color TABLE_SELECTION = new Color(0xDCEBFF);
        public static final Color WARNING_BG = new Color(0xFFF4E1);
        public static final Color WARNING_BORDER = new Color(0xEEDDCC);
        public static final Color DANGER = new Color(0xD9534F);
        public static final Color DISABLED_BG = new Color(0xEEF1F5);
        public static final Color DISABLED_TEXT = new Color(0x9AA3B1);
    }

    public static final class Metrics {
        private Metrics() {}
        public static final int ARC = 6;
        public static final Insets CARD_PADDING = new Insets(20, 20, 20, 20);
        public static final Insets BASE_PADDING = new Insets(12, 12, 12, 12);
        public static final Font FONT_BASE = new Font("Segoe UI", Font.PLAIN, 13);
        public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
        public static final Font FONT_SUBHEADING = new Font("Segoe UI", Font.BOLD, 14);
        public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    }

    public static void initLookAndFeel() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            UIManager.put("defaultFont", Metrics.FONT_BASE);
            UIManager.put("Component.arc", Metrics.ARC);
            UIManager.put("Button.arc", Metrics.ARC);
            UIManager.put("TextComponent.arc", Metrics.ARC);
            UIManager.put("ProgressBar.arc", Metrics.ARC);
            UIManager.put("ScrollBar.thumbArc", Metrics.ARC);
            UIManager.put("ScrollBar.showButtons", false);
            UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());

            UIManager.put("Panel.background", Colors.BACKGROUND);
            UIManager.put("Frame.background", Colors.BACKGROUND);

            UIManager.put("Button.background", Colors.PRIMARY);
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.hoverBackground", Colors.PRIMARY_HOVER);
            UIManager.put("Button.pressedBackground", Colors.PRIMARY_PRESSED);
            UIManager.put("Button.focusColor", Colors.PRIMARY_HOVER);
            UIManager.put("Button.borderColor", Colors.PRIMARY);
            UIManager.put("Button.padding", new InsetsUIResource(0, 16, 0, 16));

            UIManager.put("Table.rowHeight", 30);
            UIManager.put("Table.alternateRowColor", Colors.TABLE_STRIPE);
            UIManager.put("Table.selectionBackground", Colors.TABLE_SELECTION);
            UIManager.put("Table.selectionForeground", Colors.TEXT_HEADING);
            UIManager.put("Table.background", Colors.CARD);
            UIManager.put("TableHeader.background", Colors.CARD);
            UIManager.put("TableHeader.foreground", Colors.TEXT_HEADING);
            UIManager.put("TableHeader.font", Metrics.FONT_SUBHEADING);
            UIManager.put("Table.showHorizontalLines", false);
            UIManager.put("Table.showVerticalLines", false);

            UIManager.put("TabbedPane.arc", Metrics.ARC);
            UIManager.put("TabbedPane.contentAreaColor", Colors.CARD);
            UIManager.put("TabbedPane.hasFullBorder", false);
            UIManager.put("TabbedPane.tabInsets", new InsetsUIResource(10, 20, 10, 20));
            UIManager.put("TabbedPane.selectedBackground", Colors.CARD);
            UIManager.put("TabbedPane.selectedForeground", Colors.TEXT_HEADING);
            UIManager.put("TabbedPane.underlineColor", Colors.PRIMARY);
            UIManager.put("TabbedPane.underlineHeight", 3);
            UIManager.put("TabbedPane.tabSeparatorFullHeight", true);

            UIManager.put("TextField.background", Colors.CARD);
            UIManager.put("PasswordField.background", Colors.CARD);
            UIManager.put("ComboBox.background", Colors.CARD);
            UIManager.put("List.background", Colors.CARD);
        } catch (Exception ignore) {
        }
    }

    public static JPanel createHeader(String title, String avatarText) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Colors.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Colors.BORDER_SOFT),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        header.setPreferredSize(new Dimension(0, 60));
        header.setMinimumSize(new Dimension(0, 60));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel leading = new JPanel();
        leading.setLayout(new BoxLayout(leading, BoxLayout.X_AXIS));
        leading.setOpaque(false);
        leading.setAlignmentY(Component.CENTER_ALIGNMENT);
        JComponent avatar = createAvatar(avatarText);
        avatar.setAlignmentY(Component.CENTER_ALIGNMENT);
        leading.add(avatar);
        leading.add(Box.createHorizontalStrut(12));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Metrics.FONT_HEADING);
        titleLabel.setForeground(Colors.TEXT_HEADING);
        titleLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
        leading.add(titleLabel);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        center.setOpaque(false);

        JPanel trailing = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        trailing.setOpaque(false);
        trailing.setPreferredSize(new Dimension(120, 36)); // Reserve space for logout button

        header.add(leading, BorderLayout.WEST);
        header.add(center, BorderLayout.CENTER);
        header.add(trailing, BorderLayout.EAST);

        header.putClientProperty("ui.leading", leading);
        header.putClientProperty("ui.center", center);
        header.putClientProperty("ui.trailing", trailing);

        return header;
    }

    public static JPanel headerSection(JPanel header, String key) {
        Object child = header.getClientProperty(key);
        return child instanceof JPanel ? (JPanel) child : null;
    }

    public static JComponent createAvatar(String text) {
        String initials = "U";
        if (text != null && !text.isBlank()) {
            initials = text.substring(0, 1).toUpperCase();
        }
        String tooltip = (text != null && !text.isBlank()) ? text : "User";

        return new JLabel(initials, SwingConstants.CENTER) {
            {
                setPreferredSize(new Dimension(40, 40));
                setMinimumSize(new Dimension(40, 40));
                setMaximumSize(new Dimension(40, 40));
                setFont(new Font("Segoe UI", Font.BOLD, 16));
                setForeground(Color.WHITE);
                setToolTipText(tooltip);
                setOpaque(false);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Colors.PRIMARY);
                int size = Math.min(getWidth(), getHeight());
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                g2.fillOval(x, y, size, size);
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    public static JPanel createContentCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Enhanced shadow with multiple layers
                for (int i = 0; i < 3; i++) {
                    int offset = i + 1;
                    int alpha = 8 - (i * 2);
                    g2.setColor(new Color(0, 0, 0, alpha));
                    g2.fillRoundRect(offset, offset + 2, getWidth() - (offset * 2), getHeight() - (offset * 2), Metrics.ARC * 2, Metrics.ARC * 2);
                }
                
                g2.setColor(Colors.CARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Metrics.ARC * 2, Metrics.ARC * 2);
                g2.setColor(Colors.BORDER_SOFT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Metrics.ARC * 2, Metrics.ARC * 2);
                g2.dispose();
            }

            @Override
            public boolean isOpaque() {
                return false;
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(
            Metrics.CARD_PADDING.top,
            Metrics.CARD_PADDING.left,
            Metrics.CARD_PADDING.bottom,
            Metrics.CARD_PADDING.right
        ));
        return card;
    }

    public static JPanel createMaintenanceBanner() {
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        banner.setBackground(Colors.WARNING_BG);
        banner.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Colors.WARNING_BORDER));
        JLabel icon = new JLabel("\u26A0");
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        icon.setForeground(new Color(0xD97706));
        JLabel message = new JLabel("Maintenance mode: System is read-only for students & instructors");
        message.setFont(Metrics.FONT_BASE);
        message.setForeground(Colors.TEXT_BODY);
        banner.add(icon);
        banner.add(message);
        banner.setVisible(false);
        return banner;
    }

    public static void stylePrimaryButton(AbstractButton button) {
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.setBackground(Colors.PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(Metrics.FONT_BUTTON);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension prefSize = button.getPreferredSize();
        if (prefSize.height < 38) {
            button.setPreferredSize(new Dimension(prefSize.width, 38));
        }
    }

    public static void styleSecondaryButton(AbstractButton button) {
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.setBackground(Color.WHITE);
        button.setForeground(Colors.PRIMARY);
        button.setFont(Metrics.FONT_BUTTON);
        button.setBorder(BorderFactory.createCompoundBorder(
            roundedBorder(Colors.PRIMARY, 1, Metrics.ARC),
            BorderFactory.createEmptyBorder(9, 20, 9, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension prefSize = button.getPreferredSize();
        if (prefSize.height < 38) {
            button.setPreferredSize(new Dimension(prefSize.width, 38));
        }
    }

    public static void styleTertiaryButton(AbstractButton button) {
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        button.setForeground(Colors.PRIMARY);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleDangerButton(AbstractButton button) {
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.setBackground(Colors.DANGER);
        button.setForeground(Color.WHITE);
        button.setFont(Metrics.FONT_BUTTON);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension prefSize = button.getPreferredSize();
        if (prefSize.height < 38) {
            button.setPreferredSize(new Dimension(prefSize.width, 38));
        }
    }

    public static void styleFilterPill(JComponent component) {
        component.putClientProperty("JComponent.roundRect", true);
        component.setBorder(BorderFactory.createCompoundBorder(
            roundedBorder(Colors.BORDER_SUBTLE, 1, Metrics.ARC),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        component.setBackground(Color.WHITE);
        component.setOpaque(true);
    }

    public static void styleTextField(JTextField field) {
        field.putClientProperty("JComponent.roundRect", true);
        field.setBorder(BorderFactory.createCompoundBorder(
            roundedBorder(Colors.BORDER_SOFT, 1, Metrics.ARC),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setBackground(Colors.CARD);
        field.setForeground(Colors.TEXT_BODY);
        field.setCaretColor(Colors.PRIMARY);
        field.setSelectionColor(Colors.TABLE_SELECTION);
        field.setFont(Metrics.FONT_BASE);
    }

    public static JTextField createSearchField(String placeholder) {
        JTextField search = new JTextField(20);
        styleTextField(search);
        search.putClientProperty("JTextField.placeholderText", placeholder);
        search.setToolTipText(placeholder);
        search.setPreferredSize(new Dimension(search.getPreferredSize().width, 38));
        return search;
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.putClientProperty("JComponent.roundRect", true);
        spinner.setBorder(BorderFactory.createCompoundBorder(
            roundedBorder(Colors.BORDER_SOFT, 1, Metrics.ARC),
            BorderFactory.createEmptyBorder(1, 1, 1, 1)
        ));
        spinner.setBackground(Colors.CARD);
        spinner.setOpaque(true);
        spinner.setForeground(Colors.TEXT_BODY);
        for (Component component : spinner.getComponents()) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;
                button.putClientProperty("JButton.buttonType", "roundRect");
                button.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                button.setBackground(Colors.CARD);
                button.setForeground(Colors.TEXT_MUTED);
                button.setFocusPainted(false);
            } else if (component instanceof JComponent) {
                component.setBackground(Colors.CARD);
            }
        }
    }

    public static void beautifyTable(JTable table) {
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionBackground(Colors.TABLE_SELECTION);
        table.setSelectionForeground(Colors.TEXT_HEADING);
        table.setBackground(Colors.CARD);
        table.setDefaultRenderer(Object.class, new ZebraTableCellRenderer());

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
            header.setFont(Metrics.FONT_SUBHEADING);
            header.setBackground(new Color(Colors.CARD.getRGB()));
            header.setForeground(Colors.TEXT_HEADING);
            header.setReorderingAllowed(true);
            header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Colors.BORDER_SOFT),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
        }
    }

    public static JPanel createSectionHeader(String title, Icon icon) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel label = new JLabel(title, icon, JLabel.LEFT);
        label.setFont(Metrics.FONT_SUBHEADING);
        label.setForeground(Colors.TEXT_HEADING);
        panel.add(label, BorderLayout.WEST);
        return panel;
    }

    private static final String BUTTON_STYLE_KEY = "ui.originalStyleSnapshot";

    public static void applyMaintenanceState(AbstractButton button, boolean maintenanceOn) {
        ButtonStyleSnapshot snapshot = (ButtonStyleSnapshot) button.getClientProperty(BUTTON_STYLE_KEY);
        if (snapshot == null) {
            snapshot = new ButtonStyleSnapshot(
                button.getBackground(),
                button.getForeground(),
                button.getBorder(),
                button.getCursor()
            );
            button.putClientProperty(BUTTON_STYLE_KEY, snapshot);
        }

        if (maintenanceOn) {
            button.setEnabled(false);
            button.setBackground(Colors.DISABLED_BG);
            button.setForeground(Colors.DISABLED_TEXT);
            button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
            button.setCursor(Cursor.getDefaultCursor());
            button.setToolTipText("Disabled while maintenance is ON");
        } else {
            button.setEnabled(true);
            if (snapshot.background != null) {
                button.setBackground(snapshot.background);
            }
            if (snapshot.foreground != null) {
                button.setForeground(snapshot.foreground);
            }
            if (snapshot.border != null) {
                button.setBorder(snapshot.border);
            }
            button.setCursor(snapshot.cursor != null ? snapshot.cursor : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setToolTipText(null);
        }
    }

    private static final class ButtonStyleSnapshot {
        private final Color background;
        private final Color foreground;
        private final Border border;
        private final Cursor cursor;

        private ButtonStyleSnapshot(Color background, Color foreground, Border border, Cursor cursor) {
            this.background = background;
            this.foreground = foreground;
            this.border = border;
            this.cursor = cursor;
        }
    }

    public static Border roundedBorder(Color color, int thickness, int arc) {
        return new RoundedLineBorder(color, thickness, arc);
    }

    private static final class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int arc;

        private RoundedLineBorder(Color color, int thickness, int arc) {
            this.color = color;
            this.thickness = thickness;
            this.arc = arc;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            int diameter = Math.min(Math.min(width, height) - thickness, arc * 2);
            int offset = thickness / 2;
            g2.drawRoundRect(x + offset, y + offset, width - thickness, height - thickness, diameter, diameter);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int pad = thickness + 2;
            return new Insets(pad, pad, pad, pad);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            int pad = thickness + 2;
            insets.top = pad;
            insets.left = pad;
            insets.bottom = pad;
            insets.right = pad;
            return insets;
        }
    }

    private static final class ZebraTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                component.setBackground(row % 2 == 0 ? Colors.CARD : Colors.TABLE_STRIPE);
                component.setForeground(Colors.TEXT_BODY);
            } else {
                component.setBackground(Colors.TABLE_SELECTION);
                component.setForeground(Colors.TEXT_HEADING);
            }
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;
                label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            }
            return component;
        }
    }
}


