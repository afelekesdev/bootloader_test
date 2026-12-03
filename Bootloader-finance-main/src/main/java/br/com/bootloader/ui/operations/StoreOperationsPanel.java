package br.com.bootloader.ui.operations;

import br.com.bootloader.application.operations.StoreOperationsRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.ui.common.UiFactory;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Font;

/**
 * Interface de horários semanais e registro de ponto.
 */
public final class StoreOperationsPanel extends JPanel {

    private final StoreHoursPanel hoursPanel;
    private final EmployeePunchPanel punchPanel;

    public StoreOperationsPanel(AuthUser user,
                                StoreOperationsRepository repository) {
        UiFactory ui = new UiFactory();
        setLayout(new BorderLayout());
        add(ui.pageBase(
                "Gestão / Operação da loja",
                "Horários e ponto dos funcionários.",
                "Configure os dias e horários de atendimento e registre entradas e saídas."),
                BorderLayout.NORTH);

        hoursPanel = new StoreHoursPanel(user, repository);
        punchPanel = new EmployeePunchPanel(user, repository);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("Horário da loja", hoursPanel);
        tabs.addTab("Ponto dos funcionários", punchPanel);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new javax.swing.border.EmptyBorder(0, 32, 28, 32));
        wrapper.add(tabs, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
        loadHours();
        loadPunches();
    }

    public void loadHours() {
        hoursPanel.loadHours();
    }

    public void loadPunches() {
        punchPanel.loadPunches();
    }
}
