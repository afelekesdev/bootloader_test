package br.com.bootloader.ui.main;

import br.com.bootloader.application.auth.AuthenticationService;
import br.com.bootloader.application.finance.SimulationRepository;
import br.com.bootloader.application.inventory.InventoryRepository;
import br.com.bootloader.application.operations.StoreOperationsRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.ui.accessibility.AccessibilityDialog;
import br.com.bootloader.ui.common.AccessibilitySettings;
import br.com.bootloader.ui.common.AppTheme;
import br.com.bootloader.ui.dashboard.DashboardPanel;
import br.com.bootloader.ui.history.HistoryPanel;
import br.com.bootloader.ui.inventory.InventoryPanel;
import br.com.bootloader.ui.operations.StoreOperationsPanel;
import br.com.bootloader.ui.settings.SettingsPanel;
import br.com.bootloader.ui.simulator.SimulatorPanel;
import br.com.bootloader.ui.staffing.StaffingPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Janela principal que compõe os painéis da aplicação.
 */
public final class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    public MainFrame(AuthUser user,
                     AuthenticationService authenticationService,
                     SimulationRepository simulationRepository,
                     InventoryRepository inventoryRepository,
                     StoreOperationsRepository storeOperationsRepository,
                     Runnable logout) {
        super("Bootloader Finance | Simulador financeiro — " + user.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppTheme.BG);

        add(createSidebar(), BorderLayout.WEST);
        content.setBackground(AppTheme.BG);

        DashboardPanel dashboard = new DashboardPanel(() -> showPage("simulator"));
        HistoryPanel history = new HistoryPanel(user, simulationRepository);
        SimulatorPanel simulator = new SimulatorPanel(
                user, simulationRepository, dashboard, history::load);
        StaffingPanel staffing = new StaffingPanel();
        InventoryPanel inventory = new InventoryPanel(
                user, inventoryRepository);
        StoreOperationsPanel operations = new StoreOperationsPanel(
                user, storeOperationsRepository);
        SettingsPanel settings = new SettingsPanel(logout);

        content.add(dashboard, "dashboard");
        content.add(simulator, "simulator");
        content.add(staffing, "staffing");
        content.add(inventory, "inventory");
        content.add(operations, "storeOperations");
        content.add(history, "history");
        content.add(settings, "settings");
        add(content, BorderLayout.CENTER);
        showPage("dashboard");
        AccessibilitySettings.applyToWindow(this);
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(230, 0));
        side.setBackground(AppTheme.NAVY);
        side.setBorder(new EmptyBorder(25, -10, 22, 18));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("Bootloader");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel subtitle = new JLabel("FINANCE • SIMULADOR");
        subtitle.setForeground(new Color(145, 177, 161));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 9));
        side.add(brand);
        side.add(Box.createVerticalStrut(4));
        side.add(subtitle);
        side.add(Box.createVerticalStrut(42));

        JLabel menuTitle = new JLabel("MENU PRINCIPAL");
        menuTitle.setForeground(new Color(124, 157, 141));
        menuTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        side.add(menuTitle);
        side.add(Box.createVerticalStrut(12));

        addNavButton(side, "▦   Dashboard", "dashboard");
        addNavButton(side, "◈   Simulador", "simulator");
        addNavButton(side, "♙   Equipe / RH", "staffing");
        addNavButton(side, "▣   Estoque", "inventory");
        addNavButton(side, "◷   Horários e ponto", "storeOperations");
        addNavButton(side, "▤   Histórico", "history");
        addNavButton(side, "♿   Acessibilidade", "accessibility");
        addNavButton(side, "⚙   Configurações", "settings");

        side.add(Box.createVerticalGlue());
        JPanel tip = new JPanel();
        tip.setBackground(new Color(24, 57, 45));
        tip.setBorder(new EmptyBorder(14, 12, 14, 12));
        tip.setLayout(new BorderLayout(0, 7));
        JLabel tipTitle = new JLabel("Planeje seu futuro");
        tipTitle.setForeground(Color.WHITE);
        tipTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel tipText = new JLabel(
                "<html><div style='width:155px'>Pequenas decisões hoje podem gerar grandes resultados amanhã.</div></html>");
        tipText.setForeground(new Color(185, 207, 195));
        tipText.setFont(new Font("SansSerif", Font.PLAIN, 10));
        tip.add(tipTitle, BorderLayout.NORTH);
        tip.add(tipText, BorderLayout.CENTER);
        side.add(tip);
        side.add(Box.createVerticalStrut(15));
        JLabel version = new JLabel("BOOTLOADER FINANCE  •  v1.0");
        version.setForeground(new Color(105, 139, 122));
        version.setFont(new Font("SansSerif", Font.PLAIN, 9));
        side.add(version);
        return side;
    }

    private void addNavButton(JPanel side, String label, String page) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        button.setPreferredSize(new Dimension(190, 43));
        button.setForeground(AppTheme.GREEN);
        button.setBackground(AppTheme.LIGHT_GREEN);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setBorder(new EmptyBorder(0, 12, 0, 8));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> showPage(page));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                button.setBackground(new Color(210, 235, 220));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                button.setBackground(AppTheme.LIGHT_GREEN);
            }
        });
        side.add(button);
        side.add(Box.createVerticalStrut(5));
    }

    private void showPage(String page) {
        if ("accessibility".equals(page)) {
            new AccessibilityDialog(this).setVisible(true);
            return;
        }
        cardLayout.show(content, page);
    }
}
