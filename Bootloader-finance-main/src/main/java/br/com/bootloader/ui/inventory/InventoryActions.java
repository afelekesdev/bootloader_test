package br.com.bootloader.ui.inventory;

import br.com.bootloader.application.inventory.InventoryRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.domain.inventory.InventoryProduct;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.sql.SQLException;

final class InventoryActions {

    private final Component parent;
    private final AuthUser user;
    private final InventoryRepository repository;
    private final JTable table;
    private final DefaultTableModel model;
    private final Runnable reload;

    InventoryActions(Component parent, AuthUser user,
                     InventoryRepository repository, JTable table,
                     DefaultTableModel model, Runnable reload) {
        this.parent = parent;
        this.user = user;
        this.repository = repository;
        this.table = table;
        this.model = model;
        this.reload = reload;
    }

    void addProduct() {
        showProductDialog(null);
    }

    void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(parent,
                    "Selecione um produto para editar.",
                    "Nenhum produto selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        InventoryProduct product = new InventoryProduct(
                ((Number) model.getValueAt(modelRow, 0)).longValue(),
                (String) model.getValueAt(modelRow, 1),
                (String) model.getValueAt(modelRow, 2),
                ((Number) model.getValueAt(modelRow, 3)).intValue(),
                ((Number) model.getValueAt(modelRow, 4)).intValue(),
                ((Number) model.getValueAt(modelRow, 5)).doubleValue());
        showProductDialog(product);
    }

    void adjustSelected(boolean stockIn) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(parent,
                    "Selecione um produto para movimentar o estoque.",
                    "Nenhum produto selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        long productId = ((Number) model.getValueAt(modelRow, 0)).longValue();
        String productName = (String) model.getValueAt(modelRow, 1);
        Integer amount = InventoryStockDialog.show(parent, productName, stockIn);
        if (amount == null) {
            return;
        }
        int change = amount * (stockIn ? 1 : -1);
        try {
            if (!repository.adjustQuantity(productId, user.getId(), change)) {
                JOptionPane.showMessageDialog(parent,
                        "A movimentação deve manter o estoque entre zero e 1.000.000.000 unidades.",
                        "Quantidade inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            reload.run();
        } catch (SQLException ex) {
            showDatabaseError("não foi possível movimentar o estoque", ex);
        }
    }

    void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(parent,
                    "Selecione um produto para excluir.",
                    "Nenhum produto selecionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        long productId = ((Number) model.getValueAt(modelRow, 0)).longValue();
        String productName = (String) model.getValueAt(modelRow, 1);
        int option = JOptionPane.showConfirmDialog(parent,
                "Deseja excluir o produto \"" + productName + "\"?",
                "Excluir produto", JOptionPane.YES_NO_OPTION);
        if (option != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            repository.delete(productId, user.getId());
            reload.run();
        } catch (SQLException ex) {
            showDatabaseError("não foi possível excluir o produto", ex);
        }
    }

    private void showProductDialog(InventoryProduct product) {
        try {
            InventoryProduct saved = InventoryProductDialog.show(parent, product);
            if (saved == null) {
                return;
            }
            if (product == null) {
                repository.insert(saved, user.getId());
            } else {
                repository.update(saved, user.getId());
            }
            reload.run();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Informe um valor unitário numérico válido.",
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(),
                    "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError("não foi possível salvar o produto", ex);
        }
    }

    private void showDatabaseError(String action, SQLException ex) {
        JOptionPane.showMessageDialog(parent,
                "Erro no banco de dados: " + action + ".\n" + ex.getMessage(),
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }
}
