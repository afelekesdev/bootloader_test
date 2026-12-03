package br.com.bootloader.ui.inventory;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.Component;
import java.awt.GridLayout;

final class InventoryStockDialog {

    private InventoryStockDialog() {
    }

    static Integer show(Component parent, String productName, boolean stockIn) {
        JSpinner amount = new JSpinner(
                new SpinnerNumberModel(1, 1, 1_000_000_000, 1));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Produto"));
        form.add(new JLabel(productName));
        form.add(new JLabel("Quantidade"));
        form.add(amount);
        int option = JOptionPane.showConfirmDialog(parent, form,
                stockIn ? "Entrada de estoque" : "Saída de estoque",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return option == JOptionPane.OK_OPTION ? (Integer) amount.getValue() : null;
    }
}
