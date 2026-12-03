package br.com.bootloader.ui.settings;

import br.com.bootloader.ui.common.AppTheme;
import br.com.bootloader.ui.common.UiFactory;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;

/**
 * Interface de informações e preferências da aplicação.
 */
public final class SettingsPanel extends JPanel {

    private final UiFactory ui = new UiFactory();

    public SettingsPanel(Runnable logout) {
        setLayout(new BorderLayout());
        add(ui.pageBase(
                "Sistema / Configurações",
                "Preferências do simulador.",
                "Informações e premissas utilizadas nos cálculos."),
                BorderLayout.NORTH);
        JPanel card = ui.whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new javax.swing.border.EmptyBorder(17, 17, 17, 17));
        card.add(ui.sectionTitle(
                "Sobre o Bootloader Finance",
                "Simulador educacional de planejamento financeiro."));
        card.add(Box.createVerticalStrut(20));
        addInfo(card, "Método de cálculo",
                "Juros compostos com capitalização mensal e aportes ao final de cada mês.");
        addInfo(card, "Inflação",
                "A inflação informada é aplicada de forma composta para estimar o poder de compra futuro.");
        addInfo(card, "Cenários",
                "Conservador reduz a taxa mensal em 20%; otimista aumenta a taxa em 20%.");
        addInfo(card, "Privacidade",
                "O aplicativo não acessa contas bancárias nem envia seus dados para a internet.");
        addInfo(card, "Armazenamento",
                "O histórico é salvo localmente no banco SQLite bootloader-finance.db.");
        addInfo(card, "Limitação",
                "As projeções são estimativas e não representam garantia de rentabilidade.");
        card.add(Box.createVerticalStrut(8));
        JButton logoutButton = ui.secondaryButton("Sair da conta");
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.addActionListener(event -> {
            int option = JOptionPane.showConfirmDialog(this,
                    "Deseja sair da conta?",
                    "Sair da conta",
                    JOptionPane.YES_NO_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                logout.run();
            }
        });
        card.add(logoutButton);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new javax.swing.border.EmptyBorder(0, 32, 28, 32));
        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
    }

    private void addInfo(JPanel panel, String title, String description) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLabel.setForeground(AppTheme.TEXT);
        JLabel descriptionLabel = new JLabel(
                "<html><div style='width:800px;color:" +
                AppTheme.toHex(AppTheme.MUTED) + "'>" +
                description + "</div></html>");
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(descriptionLabel);
        panel.add(Box.createVerticalStrut(18));
    }
}
