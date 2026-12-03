package br.com.bootloader.ui.inventory;

import br.com.bootloader.application.inventory.InventoryRepository;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.domain.inventory.InventoryProduct;
import br.com.bootloader.ui.common.UiFactory;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Interface de cadastro e movimentação de estoque.
 */
public final class InventoryPanel extends JPanel {

    private final UiFactory ui = new UiFactory();
    private final AuthUser user;
    private final InventoryRepository repository;
    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final JLabel productCount = new JLabel("0");
    private final JLabel unitCount = new JLabel("0");
    private final JLabel inventoryValue = new JLabel(currency.format(0));
    private final JLabel lowStock = new JLabel("0");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Produto", "Categoria", "Quantidade",
                    "Mínimo", "Valor unitário", "Situação"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public InventoryPanel(AuthUser user, InventoryRepository repository) {
        this.user = user;
        this.repository = repository;
        setLayout(new BorderLayout());
        add(ui.pageBase(
                "Gestão / Estoque",
                "Controle seus produtos.",
                "Acompanhe quantidades, valores e produtos que precisam de reposição."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new javax.swing.border.EmptyBorder(0, 32, 28, 32));
        JPanel metrics = new JPanel(new GridLayout(1, 4, 10, 0));
        metrics.setOpaque(false);
        metrics.add(ui.metricCard("PRODUTOS CADASTRADOS", productCount, "Itens diferentes"));
        metrics.add(ui.metricCard("UNIDADES EM ESTOQUE", unitCount, "Volume total disponível"));
        metrics.add(ui.metricCard("VALOR DO ESTOQUE", inventoryValue, "Quantidade × valor unitário"));
        metrics.add(ui.metricCard("ESTOQUE BAIXO", lowStock, "No mínimo definido ou abaixo"));

        JPanel card = ui.whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(ui.sectionTitle(
                "Produtos",
                "Cadastre itens e registre movimentações de entrada e saída."),
                BorderLayout.NORTH);
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setBackground(new java.awt.Color(240, 245, 242));
        table.setGridColor(new java.awt.Color(232, 238, 234));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        InventoryActions inventoryActions = new InventoryActions(
                this, user, repository, table, model, this::load);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton add = ui.secondaryButton("Novo produto");
        add.addActionListener(event -> inventoryActions.addProduct());
        JButton edit = ui.secondaryButton("Editar");
        edit.addActionListener(event -> inventoryActions.editSelected());
        JButton stockIn = ui.secondaryButton("Entrada +");
        stockIn.addActionListener(event -> inventoryActions.adjustSelected(true));
        JButton stockOut = ui.secondaryButton("Saída −");
        stockOut.addActionListener(event -> inventoryActions.adjustSelected(false));
        JButton remove = ui.secondaryButton("Excluir");
        remove.addActionListener(event -> inventoryActions.deleteSelected());
        actions.add(add);
        actions.add(edit);
        actions.add(stockIn);
        actions.add(stockOut);
        actions.add(remove);
        card.add(actions, BorderLayout.SOUTH);
        body.add(metrics, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        load();
    }

    public void load() {
        try {
            List<InventoryProduct> products =
                    repository.findAll(user.getId());
            model.setRowCount(0);
            long totalUnits = 0;
            double totalValue = 0;
            int lowStockCount = 0;
            for (InventoryProduct product : products) {
                totalUnits += product.getQuantity();
                totalValue += product.getTotalValue();
                if (product.isLowStock()) {
                    lowStockCount++;
                }
                model.addRow(new Object[]{
                        product.getId(),
                        product.getName(),
                        product.getCategory(),
                        product.getQuantity(),
                        product.getMinimumQuantity(),
                        product.getUnitPrice(),
                        product.isLowStock() ? "Repor" : "Disponível"});
            }
            productCount.setText(Integer.toString(products.size()));
            unitCount.setText(Long.toString(totalUnits));
            inventoryValue.setText(currency.format(totalValue));
            lowStock.setText(Integer.toString(lowStockCount));
        } catch (SQLException ex) {
            showDatabaseError("não foi possível carregar o estoque", ex);
        }
    }

    private void showDatabaseError(String action, SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Erro no banco de dados: " + action + ".\n" + ex.getMessage(),
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }
}
