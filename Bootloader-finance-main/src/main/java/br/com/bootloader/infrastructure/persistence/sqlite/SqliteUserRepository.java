package br.com.bootloader.infrastructure.persistence.sqlite;

import br.com.bootloader.application.auth.UserCredentials;
import br.com.bootloader.application.auth.UserRepository;
import br.com.bootloader.domain.auth.AuthUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Implementação SQLite do repositório de usuários.
 */
public final class SqliteUserRepository implements UserRepository {

    private final SqliteConnectionFactory connectionFactory;

    /**
     * Cria o repositório e garante que a tabela de usuários exista.
     *
     * @param connectionFactory fábrica de conexões SQLite
     * @throws SQLException quando a tabela não puder ser criada
     */
    public SqliteUserRepository(SqliteConnectionFactory connectionFactory) throws SQLException {
        if (connectionFactory == null) {
            throw new IllegalArgumentException("A fábrica de conexões não pode ser nula.");
        }
        this.connectionFactory = connectionFactory;
        createTable();
    }

    private void createTable() throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                    "password_salt BLOB NOT NULL, password_hash BLOB NOT NULL, " +
                    "password_iterations INTEGER NOT NULL)");
        }
    }

    @Override
    public UserCredentials findCredentialsByUsername(String username) throws SQLException {
        String normalizedUsername = username.trim();
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, username, password_salt, password_hash, password_iterations " +
                     "FROM users WHERE username = ? COLLATE NOCASE")) {
            statement.setString(1, normalizedUsername);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new UserCredentials(
                        result.getLong("id"),
                        result.getString("username"),
                        result.getBytes("password_salt"),
                        result.getBytes("password_hash"),
                        result.getInt("password_iterations"));
            }
        }
    }

    @Override
    public AuthUser register(String username, byte[] passwordSalt, byte[] passwordHash, int iterations)
            throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO users (username, password_salt, password_hash, password_iterations) " +
                     "VALUES (?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username.trim());
            statement.setBytes(2, passwordSalt);
            statement.setBytes(3, passwordHash);
            statement.setInt(4, iterations);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Não foi possível criar a conta.");
                }
                return new AuthUser(keys.getLong(1), username.trim());
            }
        }
    }
}
