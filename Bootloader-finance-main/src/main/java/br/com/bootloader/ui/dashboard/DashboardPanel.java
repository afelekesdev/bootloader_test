package br.com.bootloader.ui.dashboard;

import br.com.bootloader.ui.common.AppTheme;
import br.com.bootloader.ui.common.ProjectionChart;
import br.com.bootloader.ui.common.UiFactory;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Painel de indicadores gerais da aplicação.
 */
public final class DashboardPanel extends JPanel {

    private final UiFactory ui = new UiFactory();
    private final JLabel balance = new JLabel("R$ 0,00");
    private final JLabel growth = new JLabel("+0,00%");
    private final JLabel months = new JLabel("0 meses");
    private final JLabel interest = new JLabel("R$ 0,00");
    private final ProjectionChart chart = new ProjectionChart();
    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public DashboardPanel(Runnable openSimulator) {
        setLayout(new BorderLayout());
        add(ui.pageBase(
                "Visão geral / Dashboard",
                "Grandes decisões começam com um teste.",
                "Acompanhe seus indicadores e explore possibilidades para o seu futuro financeiro."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new javax.swing.border.EmptyBorder(0, 32, 28, 32));

        JPanel metrics = new JPanel(new GridLayout(1, 4, 12, 0));
        metrics.setOpaque(false);
        metrics.add(ui.metricCard("PATRIMÔNIO PROJETADO", balance, "Saldo ao final do período"));
        metrics.add(ui.metricCard("RENTABILIDADE ESTIMADA", growth, "Retorno acumulado"));
        metrics.add(ui.metricCard("HORIZONTE", months, "Tempo da simulação"));
        metrics.add(ui.metricCard("JUROS ACUMULADOS", interest, "Rendimento estimado"));

        JPanel middle = new JPanel(new GridLayout(1, 2, 12, 0));
        middle.setOpaque(false);
        JPanel chartCard = ui.whiteCard();
        chartCard.setLayout(new BorderLayout(0, 10));
        chartCard.add(ui.sectionTitle(
                "Evolução do patrimônio",
                "Projeção do saldo ao longo do tempo"), BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);

        JPanel quick = ui.whiteCard();
        quick.setLayout(new BoxLayout(quick, BoxLayout.Y_AXIS));
        quick.add(ui.sectionTitle("Comece por um cenário", "Ajuste os valores e veja o impacto."));
        quick.add(Box.createVerticalStrut(18));
        JLabel q1 = new JLabel("<html><b>Simule seus investimentos</b><br>" +
                "<span style='color:" + AppTheme.toHex(AppTheme.MUTED) +
                "'>Informe capital inicial, aportes e taxa.</span></html>");
        q1.setFont(new Font("SansSerif", Font.PLAIN, 13));
        quick.add(q1);
        quick.add(Box.createVerticalStrut(15));
        JButton start = ui.primaryButton("Abrir simulador  →");
        start.setForeground(AppTheme.GREEN);
        start.setBackground(AppTheme.LIGHT_GREEN);
        start.setAlignmentX(0);
        start.addActionListener(event -> openSimulator.run());
        quick.add(start);
        quick.add(Box.createVerticalStrut(22));
        quick.add(new JSeparator());
        quick.add(Box.createVerticalStrut(18));
        JLabel note = new JLabel("<html><b>Como interpretar?</b><br>" +
                "<span style='color:" + AppTheme.toHex(AppTheme.MUTED) +
                "'>O resultado é uma estimativa matemática. " +
                "Taxas e retornos reais podem variar.</span></html>");
        note.setFont(new Font("SansSerif", Font.PLAIN, 12));
        quick.add(note);
        middle.add(chartCard);
        middle.add(quick);

        JPanel bottom = ui.whiteCard();
        bottom.setLayout(new BorderLayout());
        bottom.add(ui.sectionTitle(
                "Sua próxima decisão",
                "Faça uma simulação para atualizar os indicadores."),
                BorderLayout.CENTER);

        body.add(metrics, BorderLayout.NORTH);
        body.add(middle, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    public ProjectionChart getChart() {
        return chart;
    }

    public JLabel getBalance() {
        return balance;
    }

    public JLabel getGrowth() {
        return growth;
    }

    public JLabel getMonths() {
        return months;
    }

    public JLabel getInterest() {
        return interest;
    }

    public void updateSimulation(double balanceValue, double totalReturn,
                                 int monthCount, double interestValue) {
        balance.setText(currency.format(balanceValue));
        growth.setText(String.format(
                Locale.forLanguageTag("pt-BR"),
                "+%.2f%%",
                totalReturn));
        months.setText(monthCount + " meses");
        interest.setText(currency.format(interestValue));
    }
}
