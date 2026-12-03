package br.com.bootloader.ui.common;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Desenha a evolução do saldo projetado e do total investido.
 */
public final class ProjectionChart extends JPanel {

    private List<Double> balances = new ArrayList<>();
    private List<Double> investments = new ArrayList<>();

    public ProjectionChart() {
        setBackground(AppTheme.SURFACE);
        setPreferredSize(new Dimension(450, 270));
    }

    public void setData(List<Double> balances, List<Double> investments) {
        this.balances = new ArrayList<>(balances);
        this.investments = new ArrayList<>(investments);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int left = 48;
        int right = 18;
        int top = 20;
        int bottom = 35;
        int w = getWidth() - left - right;
        int h = getHeight() - top - bottom;

        g.setColor(AppTheme.GRID);
        for (int i = 0; i <= 4; i++) {
            int y = top + i * h / 4;
            g.drawLine(left, y, left + w, y);
        }
        if (balances.size() < 2) {
            g.setColor(AppTheme.CHART_LABEL);
            g.setFont(AppTheme.scaleFont(new Font("SansSerif", Font.PLAIN, 12)));
            g.drawString("Realize uma simulação para visualizar a projeção.",
                    left + 10, top + h / 2);
            g.dispose();
            return;
        }

        double max = balances.stream().mapToDouble(Double::doubleValue).max().orElse(1);
        max = Math.max(max, 1);
        drawLine(g, investments, left, top, w, h, max,
                AppTheme.INVESTMENT_LINE, false);
        drawLine(g, balances, left, top, w, h, max,
                AppTheme.GREEN, true);
        g.setFont(AppTheme.scaleFont(new Font("SansSerif", Font.PLAIN, 9)));
        g.setColor(AppTheme.MUTED);
        g.drawString("Mês 0", left, top + h + 20);
        g.drawString("Mês " + (balances.size() - 1),
                left + w - 45, top + h + 20);
        g.setColor(AppTheme.GREEN);
        g.drawLine(left + 5, 10, left + 22, 10);
        g.drawString("Saldo projetado", left + 27, 13);
        g.setColor(AppTheme.INVESTMENT_LINE);
        g.drawLine(left + 140, 10, left + 157, 10);
        g.drawString("Total investido", left + 162, 13);
        g.dispose();
    }

    private void drawLine(Graphics2D g, List<Double> values, int left, int top,
                          int w, int h, double max, Color color, boolean thicker) {
        g.setColor(color);
        g.setStroke(new BasicStroke(thicker ? 2.5f : 1.8f));
        int n = values.size();
        for (int i = 1; i < n; i++) {
            int x1 = left + (i - 1) * w / (n - 1);
            int x2 = left + i * w / (n - 1);
            int y1 = top + h - (int) (values.get(i - 1) / max * h);
            int y2 = top + h - (int) (values.get(i) / max * h);
            g.drawLine(x1, y1, x2, y2);
        }
    }
}
