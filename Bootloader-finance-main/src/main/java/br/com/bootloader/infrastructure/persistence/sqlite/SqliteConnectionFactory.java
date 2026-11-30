package br.com.bootloader.infrastructure.persistence.sqlite;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza a criação das conexões utilizadas pela persistência SQLite.
 */
public final class SqliteConnectionFactory {

    private static final String DATABASE_URL = "jdbc:sqlite:bootloader-finance.db";

    /**
     * Abre uma nova conexão com o banco SQLite da aplicação.
     *
     * @return uma conexão SQLite ativa
     * @throws SQLException quando não for possível abrir a conexão
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL);
    }

    /**
     * Retorna a URL JDBC utilizada pela aplicação.
     *
     * @return a URL do banco SQLite
     */
    public String getDatabaseUrl() {
        return DATABASE_URL;
    }
}
