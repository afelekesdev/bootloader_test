package br.com.bootloader.infrastructure.persistence.sqlite;

import br.com.bootloader.application.inventory.InventoryRepository;
import br.com.bootloader.domain.inventory.InventoryProduct;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementação SQLite do repositório de estoque.
 */
public final class SqliteInventoryRepository implements InventoryRepository {

    private final SqliteConnectionFactory connectionFactory;

    /**
     * Cria o repositório e garante que o esquema de estoque exista.
     *
     * @param connectionFactory fábrica de conexões SQLite
     * @throws SQLException quando o esquema não puder ser inicializado
     */
    public SqliteInventoryRepository(SqliteConnectionFactory connectionFactory) throws SQLException {
        if (connectionFactory == null) {
            throw new IllegalArgumentException("A fábrica de conexões não pode ser nula.");
        }
        this.connectionFactory = connectionFactory;
        initializeSchema();
    }

    private void initializeSchema() throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS inventory_products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, owner_user_id INTEGER NOT NULL, " +
                    "name TEXT NOT NULL, category TEXT NOT NULL, quantity INTEGER NOT NULL, " +
                    "minimum_quantity INTEGER NOT NULL, unit_price REAL NOT NULL)");
            statement.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_inventory_owner " +
                    "ON inventory_products(owner_user_id)");
        }
    }

    @Override
    public void insert(InventoryProduct product, long userId) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO inventory_products " +
                     "(owner_user_id, name, category, quantity, minimum_quantity, unit_price) " +
                     "VALUES (?, ?, ?, ?, ?, ?)")) {
            statement.setLong(1, userId);
            statement.setString(2, product.getName());
            statement.setString(3, product.getCategory());
            statement.setInt(4, product.getQuantity());
            statement.setInt(5, product.getMinimumQuantity());
            statement.setDouble(6, product.getUnitPrice());
            statement.executeUpdate();
        }
    }

    @Override
    public void update(InventoryProduct product, long userId) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE inventory_products SET name = ?, category = ?, quantity = ?, " +
                     "minimum_quantity = ?, unit_price = ? WHERE id = ? AND owner_user_id = ?")) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getCategory());
            statement.setInt(3, product.getQuantity());
            statement.setInt(4, product.getMinimumQuantity());
            statement.setDouble(5, product.getUnitPrice());
            statement.setLong(6, product.getId());
            statement.setLong(7, userId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("O produto não existe ou não pertence a esta conta.");
            }
        }
    }

    @Override
    public boolean adjustQuantity(long productId, long userId, int change) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE inventory_products SET quantity = quantity + ? " +
                     "WHERE id = ? AND owner_user_id = ? " +
                     "AND quantity + ? BETWEEN 0 AND 1000000000")) {
            statement.setInt(1, change);
            statement.setLong(2, productId);
            statement.setLong(3, userId);
            statement.setInt(4, change);
            if (statement.executeUpdate() == 1) {
                return true;
            }
        }

        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM inventory_products WHERE id = ? AND owner_user_id = ?")) {
            statement.setLong(1, productId);
            statement.setLong(2, userId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("O produto não existe ou não pertence a esta conta.");
                }
            }
        }
        return false;
    }

    @Override
    public void delete(long productId, long userId) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM inventory_products WHERE id = ? AND owner_user_id = ?")) {
            statement.setLong(1, productId);
            statement.setLong(2, userId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("O produto não existe ou não pertence a esta conta.");
            }
        }
    }

    @Override
    public List<InventoryProduct> findAll(long userId) throws SQLException {
        List<InventoryProduct> products = new ArrayList<>();
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, name, category, quantity, minimum_quantity, unit_price " +
                     "FROM inventory_products WHERE owner_user_id = ? " +
                     "ORDER BY name COLLATE NOCASE, id")) {
            statement.setLong(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    products.add(new InventoryProduct(
                            rows.getLong("id"),
                            rows.getString("name"),
                            rows.getString("category"),
                            rows.getInt("quantity"),
                            rows.getInt("minimum_quantity"),
                            rows.getDouble("unit_price")));
                }
            }
        }
        return products;
    }
}
