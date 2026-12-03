package br.com.bootloader.ui.accessibility;

import br.com.bootloader.ui.common.AccessibilitySettings;
import br.com.bootloader.ui.common.AppTheme;
import br.com.bootloader.ui.common.UiFactory;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;

public final class AccessibilityDialog extends JDialog {

    public AccessibilityDialog(Frame owner) {
        super(owner, "Acessibilidade", true);
        UiFactory ui = new UiFactory();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(AppTheme.BG);
        content.setBorder(new javax.swing.border.EmptyBorder(22, 24, 20, 24));
        content.add(ui.sectionTitle(
                "Preferências de acessibilidade",
                "Personalize a leitura e o contraste da interface."),
                BorderLayout.NORTH);

        JPanel options = new JPanel(new GridLayout(0, 1, 0, 10));
        options.setOpaque(false);
        JCheckBox enlargeFont = new JCheckBox("Aumentar o tamanho do texto (20%)");
        enlargeFont.setOpaque(false);
        enlargeFont.setForeground(AppTheme.TEXT);
        enlargeFont.setSelected(AccessibilitySettings.isEnlargedFont());
        JCheckBox darkMode = new JCheckBox("Ativar modo escuro");
        darkMode.setOpaque(false);
        darkMode.setForeground(AppTheme.TEXT);
        darkMode.setSelected(AccessibilitySettings.isDarkMode());
        options.add(enlargeFont);
        options.add(darkMode);
        content.add(options, BorderLayout.CENTER);

        JLabel note = new JLabel("As preferências ficam salvas para os próximos acessos.");
        note.setForeground(AppTheme.MUTED);

        JButton apply = ui.primaryButton("Aplicar");
        apply.addActionListener(event -> {
            AccessibilitySettings.apply(
                    enlargeFont.isSelected(), darkMode.isSelected());
            dispose();
        });
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(note, BorderLayout.CENTER);
        actions.add(apply, BorderLayout.EAST);
        content.add(actions, BorderLayout.SOUTH);

        setContentPane(content);
        setSize(440, 235);
        setResizable(false);
        setLocationRelativeTo(owner);
        AccessibilitySettings.applyToWindow(this);
    }
}
