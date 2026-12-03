package br.com.bootloader.ui.common;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Cria componentes Swing usados em várias telas.
 */
public final class UiFactory {

    public JPanel pageBase(String eyebrow, String title, String description) {
        JPanel page = new JPanel();
        page.setLayout(new java.awt.BorderLayout(0, 18));
        page.setBackground(AppTheme.BG);
        page.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel crumb = new JLabel(eyebrow.toUpperCase());
        crumb.setForeground(AppTheme.GREEN);
        crumb.setFont(new Font("SansSerif", Font.BOLD, 10));
        JLabel heading = new JLabel(title);
        heading.setForeground(AppTheme.TEXT);
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel desc = new JLabel(description);
        desc.setForeground(AppTheme.MUTED);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        header.add(crumb);
        header.add(Box.createVerticalStrut(7));
        header.add(heading);
        header.add(Box.createVerticalStrut(5));
        header.add(desc);
        page.add(header, java.awt.BorderLayout.NORTH);
        return page;
    }

    public JPanel whiteCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
                new LineBorder(new Color(230, 236, 232)),
                new EmptyBorder(17, 17, 17, 17)));
        return panel;
    }

    public JPanel sectionTitle(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setForeground(AppTheme.TEXT);
        heading.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel description = new JLabel(subtitle);
        description.setForeground(AppTheme.MUTED);
        description.setFont(new Font("SansSerif", Font.PLAIN, 10));
        panel.add(heading);
        panel.add(Box.createVerticalStrut(4));
        panel.add(description);
        return panel;
    }

    public JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(AppTheme.PRIMARY_BUTTON);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    public JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(AppTheme.GREEN);
        button.setBackground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(
                new LineBorder(new Color(202, 220, 210)),
                new EmptyBorder(8, 12, 8, 12)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    public JTextField addField(JPanel panel, String label, String value) {
        panel.add(fieldLabel(label));
        panel.add(Box.createVerticalStrut(6));
        JTextField field = new JTextField(value);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setPreferredSize(new Dimension(250, 36));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(AppTheme.TEXT);
        field.setBackground(new Color(250, 252, 251));
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(222, 231, 226)),
                new EmptyBorder(7, 9, 7, 9)));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
        return field;
    }

    public JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(74, 91, 82));
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        return label;
    }

    public void styleCombo(JComboBox<String> combo) {
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        combo.setPreferredSize(new Dimension(260, 36));
        combo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        combo.setBackground(Color.WHITE);
    }

    public JPanel metricCard(String title, JLabel value, String hint) {
        return metricCard(new JLabel(title), value, hint);
    }

    public JPanel metricCard(JLabel title, JLabel value, String hint) {
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        title.setForeground(AppTheme.MUTED);
        title.setFont(new Font("SansSerif", Font.BOLD, 9));
        value.setForeground(AppTheme.TEXT);
        value.setFont(new Font("SansSerif", Font.BOLD, 21));
        JLabel hintLabel = new JLabel(hint);
        hintLabel.setForeground(AppTheme.MUTED);
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        card.add(title);
        card.add(Box.createVerticalStrut(13));
        card.add(value);
        card.add(Box.createVerticalStrut(8));
        card.add(hintLabel);
        return card;
    }
}
