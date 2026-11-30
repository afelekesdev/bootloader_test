package br.com.bootloader.ui.staffing;

import br.com.bootloader.application.finance.StaffingCalculator;
import br.com.bootloader.ui.common.AppTheme;
import br.com.bootloader.ui.common.NumberParser;
import br.com.bootloader.ui.common.UiFactory;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Interface da calculadora de impacto de contratação e demissão.
 */
public final class StaffingPanel extends JPanel {

    private final UiFactory ui = new UiFactory();
    private final StaffingCalculator calculator = new StaffingCalculator();
    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private final JComboBox<String> actionBox =
            new JComboBox<>(new String[]{"Contratar", "Demitir"});
    private final javax.swing.JTextField employeeCountField;
    private final javax.swing.JTextField employeeSalaryField;
    private final javax.swing.JTextField employerCostsField;
    private final javax.swing.JTextField employeeRevenueField;
    private final javax.swing.JTextField oneTimeCostField;
    private final JLabel benefitLabel = new JLabel("GANHO MENSAL ESTIMADO");
    private final JLabel costLabel = new JLabel("CUSTO MENSAL ESTIMADO");
    private final JLabel benefitResult = new JLabel("—");
    private final JLabel costResult = new JLabel("—");
    private final JLabel oneTimeResult = new JLabel("—");
    private final JLabel monthlyResult = new JLabel("—");
    private final JLabel yearResult = new JLabel("—");

    public StaffingPanel() {
        setLayout(new BorderLayout());
        add(ui.pageBase(
                "Ferramentas / Equipe",
                "Impacto de contratações e demissões.",
                "Estime como a mudança no quadro de funcionários afeta custos e ganhos."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(new javax.swing.border.EmptyBorder(0, 32, 28, 32));
        JPanel form = ui.whiteCard();
        form.setPreferredSize(new java.awt.Dimension(360, 0));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(ui.sectionTitle(
                "Dados da equipe",
                "Informe seus custos e ganhos estimados por empregado."));
        form.add(Box.createVerticalStrut(18));
        ui.styleCombo(actionBox);
        addComboField(form, "Ação", actionBox);
        employeeCountField = ui.addField(form, "Quantidade de empregados", "1");
        employeeSalaryField = ui.addField(
                form, "Salário bruto mensal por empregado (R$)", "3000");
        employerCostsField = ui.addField(
                form, "Encargos e benefícios sobre a folha (%)", "30");
        employeeRevenueField = ui.addField(
                form, "Ganho/receita mensal estimado por empregado (R$)", "5000");
        oneTimeCostField = ui.addField(
                form, "Custo pontual por empregado (R$)", "0");
        JButton calculate = ui.primaryButton("Calcular impacto");
        calculate.setAlignmentX(Component.LEFT_ALIGNMENT);
        calculate.addActionListener(event -> calculate());
        form.add(calculate);

        JPanel results = ui.whiteCard();
        results.setLayout(new BorderLayout(0, 14));
        results.add(ui.sectionTitle(
                "Resultado estimado",
                "Contratação: compara receita com folha. Demissão: compara folha economizada com receita perdida."),
                BorderLayout.NORTH);
        JPanel metrics = new JPanel(new GridLayout(0, 2, 10, 10));
        metrics.setOpaque(false);
        metrics.add(ui.metricCard(benefitLabel, benefitResult,
                "Receita na contratação ou folha economizada na demissão"));
        metrics.add(ui.metricCard(costLabel, costResult,
                "Folha na contratação ou receita perdida na demissão"));
        metrics.add(ui.metricCard("CUSTO PONTUAL TOTAL", oneTimeResult,
                "Admissão ou desligamento para o grupo informado"));
        metrics.add(ui.metricCard("IMPACTO LÍQUIDO MENSAL", monthlyResult,
                "Ganho mensal menos custo mensal"));
        metrics.add(ui.metricCard("IMPACTO LÍQUIDO NO 1º ANO", yearResult,
                "12 meses de impacto menos o custo pontual"));
        results.add(metrics, BorderLayout.CENTER);
        JLabel assumptions = new JLabel("<html><div style='width:440px'>" +
                "Estimativa simplificada: encargos e benefícios são aplicados como percentual do salário. " +
                "O custo pontual representa admissão ou desligamento por empregado. " +
                "Não inclui impostos específicos, multas, aviso prévio ou variações reais de produtividade; " +
                "informe esses valores nas estimativas para aproximar o resultado.</div></html>");
        assumptions.setForeground(AppTheme.MUTED);
        assumptions.setFont(new Font("SansSerif", Font.PLAIN, 11));
        assumptions.setBorder(new javax.swing.border.EmptyBorder(10, 4, 4, 4));
        results.add(assumptions, BorderLayout.SOUTH);

        actionBox.addActionListener(event -> {
            updateLabels();
            benefitResult.setText("—");
            costResult.setText("—");
            oneTimeResult.setText("—");
            monthlyResult.setText("—");
            yearResult.setText("—");
        });
        body.add(form, BorderLayout.WEST);
        body.add(results, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private void addComboField(JPanel panel, String labelText,
                               JComboBox<String> combo) {
        panel.add(ui.fieldLabel(labelText));
        panel.add(Box.createVerticalStrut(6));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(combo);
        panel.add(Box.createVerticalStrut(12));
    }

    private void updateLabels() {
        boolean hiring = actionBox.getSelectedIndex() == 0;
        benefitLabel.setText(hiring
                ? "GANHO MENSAL ESTIMADO"
                : "ECONOMIA MENSAL ESTIMADA");
        costLabel.setText(hiring
                ? "CUSTO MENSAL ESTIMADO"
                : "PERDA MENSAL ESTIMADA");
    }

    private void calculate() {
        try {
            int employeeCount =
                    Integer.parseInt(employeeCountField.getText().trim());
            double salary = NumberParser.parse(employeeSalaryField.getText());
            double employerCosts =
                    NumberParser.parse(employerCostsField.getText());
            double revenue =
                    NumberParser.parse(employeeRevenueField.getText());
            double oneTime =
                    NumberParser.parse(oneTimeCostField.getText());
            StaffingCalculator.Result result = calculator.calculate(
                    employeeCount,
                    salary,
                    employerCosts,
                    revenue,
                    oneTime,
                    actionBox.getSelectedIndex() == 0);
            updateLabels();
            benefitResult.setText(currency.format(result.benefit()));
            costResult.setText(currency.format(result.cost()));
            oneTimeResult.setText(currency.format(result.oneTimeTotal()));
            monthlyResult.setText(formatImpact(result.monthlyImpact()));
            monthlyResult.setForeground(result.monthlyImpact() >= 0
                    ? AppTheme.GREEN
                    : new Color(180, 55, 55));
            yearResult.setText(formatImpact(result.firstYearImpact()));
            yearResult.setForeground(result.firstYearImpact() >= 0
                    ? AppTheme.GREEN
                    : new Color(180, 55, 55));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Confira a quantidade e os valores informados.",
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Não foi possível calcular", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String formatImpact(double value) {
        return (value > 0 ? "+" : "") + currency.format(value);
    }
}
