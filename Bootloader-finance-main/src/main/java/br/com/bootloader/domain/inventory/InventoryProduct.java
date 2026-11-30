package br.com.bootloader.domain.inventory;

/**
 * Representa um produto cadastrado no estoque.
 */
public final class InventoryProduct {

    private final long id;
    private final String name;
    private final String category;
    private final int quantity;
    private final int minimumQuantity;
    private final double unitPrice;

    /**
     * Cria um produto de estoque.
     *
     * @param id identificador do produto
     * @param name nome do produto
     * @param category categoria do produto
     * @param quantity quantidade atual
     * @param minimumQuantity estoque mínimo
     * @param unitPrice valor unitário
     */
    public InventoryProduct(long id, String name, String category, int quantity,
                            int minimumQuantity, double unitPrice) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }
        if (quantity < 0 || quantity > 1_000_000_000) {
            throw new IllegalArgumentException("A quantidade deve estar entre zero e 1.000.000.000.");
        }
        if (minimumQuantity < 0 || minimumQuantity > 1_000_000_000) {
            throw new IllegalArgumentException("O estoque mínimo deve estar entre zero e 1.000.000.000.");
        }
        if (!Double.isFinite(unitPrice) || unitPrice < 0
                || !Double.isFinite(unitPrice * quantity)) {
            throw new IllegalArgumentException("Informe um valor unitário válido e não negativo.");
        }

        this.id = id;
        this.name = name.trim();
        this.category = category == null || category.trim().isEmpty()
                ? "Sem categoria"
                : category.trim();
        this.quantity = quantity;
        this.minimumQuantity = minimumQuantity;
        this.unitPrice = unitPrice;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinimumQuantity() {
        return minimumQuantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    /**
     * Indica se a quantidade atual alcançou ou ficou abaixo do estoque mínimo.
     *
     * @return {@code true} quando houver necessidade de reposição
     */
    public boolean isLowStock() {
        return quantity <= minimumQuantity;
    }

    /**
     * Calcula o valor total deste produto em estoque.
     *
     * @return quantidade multiplicada pelo valor unitário
     */
    public double getTotalValue() {
        return quantity * unitPrice;
    }
}
