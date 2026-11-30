package br.com.bootloader.ui.operations;

import br.com.bootloader.application.operations.StoreOperationsRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.domain.operations.StoreHours;
import br.com.bootloader.domain.operations.TimePunch;
import br.com.bootloader.ui.common.UiFactory;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTabbedPane;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Interface de horários semanais e registro de ponto.
 */
public final class StoreOperationsPanel extends JPanel {

    private final UiFactory ui = new UiFactory();
    private final AuthUser user;
    private final StoreOperationsRepository repository;
    private final DefaultTableModel hoursModel = new DefaultTableModel(
            new Object[]{"Dia", "Situação", "Abertura", "Fechamento",
                    "Dia da semana"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable hoursTable = new JTable(hoursModel);
    private final DefaultTableModel punchModel = new DefaultTableModel(
            new Object[]{"Funcionário", "Data", "Entrada", "Saída"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTextField employeeNameField = new JTextField(22);

    public StoreOperationsPanel(AuthUser user,
                                StoreOperationsRepository repository) {
        this.user = user;
        this.repository = repository;
        setLayout(new BorderLayout());
        add(ui.pageBase(
                "Gestão / Operação da loja",
                "Horários e ponto dos funcionários.",
                "Configure os dias e horários de atendimento e registre entradas e saídas."),
                BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("Horário da loja", createHoursPanel());
        tabs.addTab("Ponto dos funcionários", createPunchPanel());
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new javax.swing.border.EmptyBorder(0, 32, 28, 32));
        wrapper.add(tabs, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
        loadHours();
        loadPunches();
    }

    private JPanel createHoursPanel() {
        JPanel card = ui.whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(ui.sectionTitle(
                "Funcionamento semanal",
                "Defina os dias e horários em que a loja atende."),
                BorderLayout.NORTH);
        styleTable(hoursTable);
        hoursTable.getColumnModel().getColumn(4).setMinWidth(0);
        hoursTable.getColumnModel().getColumn(4).setMaxWidth(0);
        hoursTable.getColumnModel().getColumn(4).setPreferredWidth(0);
        card.add(new JScrollPane(hoursTable), BorderLayout.CENTER);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        JButton edit = ui.secondaryButton("Editar dia selecionado");
        edit.addActionListener(event -> editSelectedHours());
        footer.add(edit);
        card.add(footer, BorderLayout.SOUTH);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new javax.swing.border.EmptyBorder(12, 0, 0, 0));
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPunchPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setBorder(new javax.swing.border.EmptyBorder(12, 0, 0, 0));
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
        panel.add(punchCard, BorderLayout.NORTH);
        panel.add(historyCard, BorderLayout.CENTER);
        return panel;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setBackground(new java.awt.Color(240, 245, 242));
        table.setGridColor(new java.awt.Color(232, 238, 234));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void editSelectedHours() {
        int selectedRow = hoursTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um dia para editar.",
                    "Nenhum dia selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int row = hoursTable.convertRowIndexToModel(selectedRow);
        int day = ((Number) hoursModel.getValueAt(row, 4)).intValue();
        boolean isOpen = "Aberta".equals(hoursModel.getValueAt(row, 1));
        JCheckBox open = new JCheckBox("Loja aberta neste dia", isOpen);
        JTextField opensAt =
                new JTextField((String) hoursModel.getValueAt(row, 2));
        JTextField closesAt =
                new JTextField((String) hoursModel.getValueAt(row, 3));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Dia"));
        form.add(new JLabel(weekdayName(day)));
        form.add(new JLabel("Funcionamento"));
        form.add(open);
        form.add(new JLabel("Abertura (HH:mm)"));
        form.add(opensAt);
        form.add(new JLabel("Fechamento (HH:mm)"));
        form.add(closesAt);
        int option = JOptionPane.showConfirmDialog(this, form,
                "Editar horário da loja",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            LocalTime opening = LocalTime.parse(opensAt.getText().trim());
            LocalTime closing = LocalTime.parse(closesAt.getText().trim());
            if (open.isSelected() && !closing.isAfter(opening)) {
                throw new IllegalArgumentException(
                        "O fechamento deve ser depois da abertura.");
            }
            repository.saveHours(
                    user.getId(), day, open.isSelected(), opening, closing);
            loadHours();
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Informe os horários no formato HH:mm, por exemplo 09:00.",
                    "Horário inválido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Horário inválido", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError("não foi possível salvar o horário", ex);
        }
    }

    public void loadHours() {
        try {
            repository.ensureDefaultHours(user.getId());
            hoursModel.setRowCount(0);
            for (StoreHours hours : repository.findHours(user.getId())) {
                hoursModel.addRow(new Object[]{
                        weekdayName(hours.getDayOfWeek()),
                        hours.isOpen() ? "Aberta" : "Fechada",
                        hours.getOpeningTime().format(
                                DateTimeFormatter.ofPattern("HH:mm")),
                        hours.getClosingTime().format(
                                DateTimeFormatter.ofPattern("HH:mm")),
                        hours.getDayOfWeek()});
            }
        } catch (SQLException ex) {
            showDatabaseError("não foi possível carregar os horários", ex);
        }
    }

    private String weekdayName(int day) {
        String[] names = {"", "Segunda-feira", "Terça-feira", "Quarta-feira",
                "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"};
        return names[day];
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

    private void showDatabaseError(String action, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Erro no banco de dados: " + action + ".\n" + ex.getMessage(),
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }
}
