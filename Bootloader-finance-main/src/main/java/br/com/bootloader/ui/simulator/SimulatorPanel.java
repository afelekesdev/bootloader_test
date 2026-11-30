package br.com.bootloader.ui.simulator;

import br.com.bootloader.application.finance.SimulationCalculator;
import br.com.bootloader.application.finance.SimulationRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.domain.finance.Simulation;
import br.com.bootloader.infrastructure.export.CsvExporter;
import br.com.bootloader.ui.dashboard.DashboardPanel;
import br.com.bootloader.ui.common.NumberParser;
import br.com.bootloader.ui.common.ProjectionChart;
import br.com.bootloader.ui.common.UiFactory;

import java.awt.BorderLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Interface de configuração e execução do simulador financeiro.
 */
public final class SimulatorPanel extends JPanel {

    private final UiFactory ui = new UiFactory();
    private final AuthUser user;
    private final SimulationRepository repository;
    private final SimulationCalculator calculator = new SimulationCalculator();
    private final CsvExporter csvExporter = new CsvExporter();
    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private final JTextField initialField;
    private final JTextField monthlyField;
    private final JTextField rateField;
    private final JTextField monthsField;
    private final JTextField inflationField;
    private final JComboBox<String> scenarioBox;
    private final JLabel resultBalance = new JLabel("—");
    private final JLabel resultInvested = new JLabel("—");
    private final JLabel resultInterest = new JLabel("—");
    private final JLabel resultReturn = new JLabel("—");
    private final ProjectionChart chart = new ProjectionChart();
    private final DashboardPanel dashboard;
    private final Runnable onSaved;

    private Simulation lastSimulation;

    public SimulatorPanel(AuthUser user, SimulationRepository repository,
                          DashboardPanel dashboard, Runnable onSaved) {
        this.user = user;
        this.repository = repository;
        this.dashboard = dashboard;
        this.onSaved = onSaved;
        setLayout(new BorderLayout());
        add(ui.pageBase(
                "Ferramentas / Simulador",
                "Configure seu cenário.",
                "Preencha os dados abaixo para projetar a evolução do seu dinheiro."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(new javax.swing.border.EmptyBorder(0, 32, 28, 32));
        JPanel form = ui.whiteCard();
        form.setPreferredSize(new java.awt.Dimension(330, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(ui.sectionTitle("Dados da simulação", "Você pode alterar os valores quando quiser."));
        form.add(Box.createVerticalStrut(18));

        initialField = ui.addField(form, "Investimento inicial (R$)", "10000");
        monthlyField = ui.addField(form, "Aporte mensal (R$)", "500");
        rateField = ui.addField(form, "Taxa de juros mensal (%)", "0.8");
        monthsField = ui.addField(form, "Prazo (meses)", "36");
        inflationField = ui.addField(form, "Inflação mensal estimada (%)", "0.3");
        JLabel scenarioLabel = ui.fieldLabel("Cenário de rentabilidade");
        scenarioBox = new JComboBox<>(new String[]{
                "Personalizado",
                "Conservador (-20% da taxa)",
                "Otimista (+20% da taxa)"});
        ui.styleCombo(scenarioBox);
        form.add(scenarioLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(scenarioBox);
        form.add(Box.createVerticalStrut(18));
        JButton calculate = ui.primaryButton("Calcular simulação");
        calculate.setAlignmentX(0);
        calculate.addActionListener(event -> calculate());
        form.add(calculate);
        form.add(Box.createVerticalStrut(9));
        JButton reset = ui.secondaryButton("Restaurar valores");
        reset.setAlignmentX(0);
        reset.addActionListener(event -> resetValues());
        form.add(reset);

        JPanel results = new JPanel(new BorderLayout(0, 13));
        results.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(2, 2, 10, 10));
        metrics.setOpaque(false);
        metrics.add(ui.metricCard("SALDO FINAL", resultBalance, "Valor projetado"));
        metrics.add(ui.metricCard("TOTAL INVESTIDO", resultInvested, "Capital + aportes"));
        metrics.add(ui.metricCard("JUROS GANHOS", resultInterest, "Rendimento nominal"));
        metrics.add(ui.metricCard("PODER DE COMPRA", resultReturn, "Saldo descontada a inflação"));

        JPanel chartCard = ui.whiteCard();
        chartCard.setLayout(new BorderLayout(0, 8));
        chartCard.add(ui.sectionTitle(
                "Projeção financeira",
                "Comparação entre valor investido e saldo acumulado"),
                BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton save = ui.secondaryButton("Salvar no histórico");
        save.addActionListener(event -> save());
        JButton export = ui.secondaryButton("Exportar CSV");
        export.addActionListener(event -> exportCsv());
        actions.add(save);
        actions.add(export);
        results.add(metrics, BorderLayout.NORTH);
        results.add(chartCard, BorderLayout.CENTER);
        results.add(actions, BorderLayout.SOUTH);
        body.add(form, BorderLayout.WEST);
        body.add(results, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private void resetValues() {
        initialField.setText("10000");
        monthlyField.setText("500");
        rateField.setText("0.8");
        monthsField.setText("36");
        inflationField.setText("0.3");
        scenarioBox.setSelectedIndex(0);
    }

    private void calculate() {
        try {
            double initial = NumberParser.parse(initialField.getText());
            double monthly = NumberParser.parse(monthlyField.getText());
            double rate = NumberParser.parse(rateField.getText()) / 100.0;
            int months = Integer.parseInt(monthsField.getText().trim());
            double inflation = NumberParser.parse(inflationField.getText()) / 100.0;
            String scenario = (String) scenarioBox.getSelectedItem();
            lastSimulation = calculator.calculate(
                    initial, monthly, rate, months, inflation, scenario);

            resultBalance.setText(currency.format(lastSimulation.getBalance()));
            resultInvested.setText(currency.format(lastSimulation.getInvested()));
            resultInterest.setText(currency.format(lastSimulation.getInterest()));
            resultReturn.setText(currency.format(lastSimulation.getRealBalance()));
            chart.setData(lastSimulation.getBalances(), lastSimulation.getInvestments());
            dashboard.updateSimulation(
                    lastSimulation.getBalance(),
                    lastSimulation.getTotalReturn(),
                    lastSimulation.getMonths(),
                    lastSimulation.getInterest());
            dashboard.getChart().setData(
                    lastSimulation.getBalances(),
                    lastSimulation.getInvestments());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Confira os campos: utilize números válidos. Para decimais, use ponto ou vírgula.",
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Não foi possível calcular", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void save() {
        if (lastSimulation == null) {
            JOptionPane.showMessageDialog(this,
                    "Calcule uma simulação antes de salvar.");
            return;
        }
        try {
            repository.insert(lastSimulation, user.getId());
            if (onSaved != null) {
                onSaved.run();
            }
            JOptionPane.showMessageDialog(this,
                    "Simulação salva no banco de dados.");
        } catch (SQLException ex) {
            showDatabaseError("não foi possível salvar", ex);
        }
    }

    private void exportCsv() {
        if (lastSimulation == null) {
            JOptionPane.showMessageDialog(this,
                    "Calcule uma simulação antes de exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("simulacao-financeira.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                csvExporter.export(lastSimulation, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this,
                        "Arquivo CSV exportado com sucesso.");
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Erro ao exportar: " + ex.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDatabaseError(String action, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Erro no banco de dados: " + action + ".\n" + ex.getMessage(),
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }
}
