package br.com.bootloader.ui.history;

import br.com.bootloader.application.finance.SimulationRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.domain.finance.Simulation;
import br.com.bootloader.ui.common.UiFactory;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Interface do histórico persistido de simulações.
 */
public final class HistoryPanel extends JPanel {

    private final UiFactory ui = new UiFactory();
    private final AuthUser user;
    private final SimulationRepository repository;
    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Data", "Cenário", "Investimento",
                    "Saldo final", "Juros"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public HistoryPanel(AuthUser user, SimulationRepository repository) {
        this.user = user;
        this.repository = repository;
        setLayout(new BorderLayout());
        add(ui.pageBase(
                "Dados / Histórico",
                "Suas simulações anteriores.",
                "Consulte os cenários que você calculou e salvou nesta sessão."),
                BorderLayout.NORTH);
        JPanel card = ui.whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new javax.swing.border.EmptyBorder(17, 17, 17, 17));
        card.add(ui.sectionTitle(
                "Simulações salvas",
                "Os dados ficam armazenados no banco SQLite local."),
                BorderLayout.NORTH);
        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setBackground(new java.awt.Color(240, 245, 242));
        table.setGridColor(new java.awt.Color(232, 238, 234));
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton clear = ui.secondaryButton("Limpar histórico");
        clear.addActionListener(event -> clear());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(clear);
        card.add(footer, BorderLayout.SOUTH);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new javax.swing.border.EmptyBorder(0, 32, 28, 32));
        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
        load();
    }

    public void load() {
        try {
            model.setRowCount(0);
            for (Simulation simulation : repository.findAll(user.getId())) {
                addRow(simulation);
            }
        } catch (SQLException ex) {
            showDatabaseError("não foi possível carregar", ex);
        }
    }

    private void addRow(Simulation simulation) {
        model.addRow(new Object[]{
                simulation.getDate().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                simulation.getScenario(),
                currency.format(simulation.getInvested()),
                currency.format(simulation.getBalance()),
                currency.format(simulation.getInterest())});
    }

    private void clear() {
        int option = JOptionPane.showConfirmDialog(this,
                "Deseja apagar todas as simulações salvas?",
                "Limpar histórico",
                JOptionPane.YES_NO_OPTION);
        if (option == JOptionPane.YES_OPTION) {
            try {
                repository.clear(user.getId());
                model.setRowCount(0);
            } catch (SQLException ex) {
                showDatabaseError("não foi possível limpar", ex);
            }
        }
    }

    private void showDatabaseError(String action, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Erro no banco de dados: " + action + ".\n" + ex.getMessage(),
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }
}
