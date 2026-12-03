package br.com.bootloader.ui.operations;

import br.com.bootloader.application.operations.StoreOperationsRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.domain.operations.TimePunch;
import br.com.bootloader.ui.common.UiFactory;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

final class EmployeePunchPanel extends JPanel {

    private final UiFactory ui = new UiFactory();
    private final AuthUser user;
    private final StoreOperationsRepository repository;
    private final DefaultTableModel punchModel = new DefaultTableModel(
            new Object[]{"Funcionário", "Data", "Entrada", "Saída"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTextField employeeNameField = new JTextField(22);

    EmployeePunchPanel(AuthUser user, StoreOperationsRepository repository) {
        this.user = user;
        this.repository = repository;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(new javax.swing.border.EmptyBorder(12, 0, 0, 0));

        JPanel punchCard = ui.whiteCard();
        punchCard.setLayout(new BorderLayout(0, 12));
        punchCard.add(ui.sectionTitle(
                "Registrar ponto",
                "Use o mesmo nome do funcionário para registrar entrada e saída."),
                BorderLayout.NORTH);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        form.setOpaque(false);
        form.add(ui.fieldLabel("Nome do funcionário"));
        employeeNameField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        employeeNameField.setPreferredSize(new java.awt.Dimension(220, 36));
        form.add(employeeNameField);
        JButton entry = ui.secondaryButton("Registrar entrada");
        entry.addActionListener(event -> registerPunch(true));
        JButton exit = ui.secondaryButton("Registrar saída");
        exit.addActionListener(event -> registerPunch(false));
        form.add(entry);
        form.add(exit);
        punchCard.add(form, BorderLayout.CENTER);

        JPanel historyCard = ui.whiteCard();
        historyCard.setLayout(new BorderLayout(0, 12));
        historyCard.add(ui.sectionTitle(
                "Registros recentes",
                "Os registros de ponto são salvos com data e hora."),
                BorderLayout.NORTH);
        JTable table = new JTable(punchModel);
        styleTable(table);
        historyCard.add(new JScrollPane(table), BorderLayout.CENTER);
        add(punchCard, BorderLayout.NORTH);
        add(historyCard, BorderLayout.CENTER);
    }

    public void loadPunches() {
        try {
            punchModel.setRowCount(0);
            DateTimeFormatter dateFormat =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormat =
                    DateTimeFormatter.ofPattern("HH:mm");
            for (TimePunch punch :
                    repository.findTimePunches(user.getId())) {
                punchModel.addRow(new Object[]{
                        punch.getEmployeeName(),
                        punch.getEntryTime().toLocalDate().format(dateFormat),
                        punch.getEntryTime().toLocalTime().format(timeFormat),
                        punch.getExitTime() == null
                                ? "Pendente"
                                : punch.getExitTime().toLocalTime().format(timeFormat)});
            }
        } catch (SQLException ex) {
            showDatabaseError("não foi possível carregar os registros de ponto", ex);
        }
    }

    private void registerPunch(boolean entry) {
        String employeeName = employeeNameField.getText().trim();
        if (employeeName.isEmpty() || employeeName.length() > 80) {
            JOptionPane.showMessageDialog(this,
                    "Informe um nome de funcionário com até 80 caracteres.",
                    "Nome inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            boolean recorded = entry
                    ? repository.clockIn(
                            user.getId(), employeeName, LocalDateTime.now())
                    : repository.clockOut(
                            user.getId(), employeeName, LocalDateTime.now());
            if (!recorded) {
                JOptionPane.showMessageDialog(this, entry
                        ? "Este funcionário já tem uma entrada sem saída registrada."
                        : "Não há uma entrada sem saída para este funcionário.",
                        "Ponto não registrado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            loadPunches();
            JOptionPane.showMessageDialog(this, entry
                    ? "Entrada registrada com sucesso."
                    : "Saída registrada com sucesso.",
                    "Ponto registrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError("não foi possível registrar o ponto", ex);
        }
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(240, 245, 242));
        table.setGridColor(new Color(232, 238, 234));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void showDatabaseError(String action, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Erro no banco de dados: " + action + ".\n" + ex.getMessage(),
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }
}
