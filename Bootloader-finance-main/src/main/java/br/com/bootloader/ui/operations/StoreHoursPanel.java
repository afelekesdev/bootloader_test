package br.com.bootloader.ui.operations;

import br.com.bootloader.application.operations.StoreOperationsRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.domain.operations.StoreHours;
import br.com.bootloader.ui.common.UiFactory;

import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

final class StoreHoursPanel extends JPanel {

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

    StoreHoursPanel(AuthUser user, StoreOperationsRepository repository) {
        this.user = user;
        this.repository = repository;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new javax.swing.border.EmptyBorder(12, 0, 0, 0));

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
        add(card, BorderLayout.CENTER);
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

    private String weekdayName(int day) {
        String[] names = {"", "Segunda-feira", "Terça-feira", "Quarta-feira",
                "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"};
        return names[day];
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
