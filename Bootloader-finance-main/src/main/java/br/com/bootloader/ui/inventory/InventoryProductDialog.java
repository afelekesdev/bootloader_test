package br.com.bootloader.ui.inventory;

import br.com.bootloader.domain.inventory.InventoryProduct;
import br.com.bootloader.ui.common.NumberParser;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.Component;
import java.awt.GridLayout;

final class InventoryProductDialog {

    private InventoryProductDialog() {
    }

    static InventoryProduct show(Component parent, InventoryProduct product) {
        JTextField name = new JTextField(product == null ? "" : product.getName());
        JTextField category = new JTextField(
                product == null ? "" : product.getCategory());
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(
                product == null ? 0 : product.getQuantity(),
                0, 1_000_000_000, 1));
        JSpinner minimum = new JSpinner(new SpinnerNumberModel(
                product == null ? 0 : product.getMinimumQuantity(),
                0, 1_000_000_000, 1));
        JTextField unitPrice = new JTextField(
                product == null ? "0" : Double.toString(product.getUnitPrice()));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nome do produto"));
        form.add(name);
        form.add(new JLabel("Categoria"));
        form.add(category);
        form.add(new JLabel("Quantidade atual"));
        form.add(quantity);
        form.add(new JLabel("Estoque mínimo"));
        form.add(minimum);
        form.add(new JLabel("Valor unitário (R$)"));
        form.add(unitPrice);
        int option = JOptionPane.showConfirmDialog(parent, form,
                product == null ? "Cadastrar produto" : "Editar produto",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return null;
        }
        return new InventoryProduct(
                product == null ? 0 : product.getId(),
                name.getText().trim(),
                category.getText().trim(),
                (Integer) quantity.getValue(),
                (Integer) minimum.getValue(),
                NumberParser.parse(unitPrice.getText()));
    }
}
