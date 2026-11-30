package br.com.bootloader.infrastructure.persistence.sqlite;

import br.com.bootloader.application.operations.StoreOperationsRepository;
import br.com.bootloader.domain.operations.StoreHours;
import br.com.bootloader.domain.operations.TimePunch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementação SQLite dos horários da loja e registros de ponto.
 */
public final class SqliteStoreOperationsRepository implements StoreOperationsRepository {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final SqliteConnectionFactory connectionFactory;

    /**
     * Cria o repositório e garante que as tabelas necessárias existam.
     *
     * @param connectionFactory fábrica de conexões SQLite
     * @throws SQLException quando o esquema não puder ser inicializado
     */
    public SqliteStoreOperationsRepository(SqliteConnectionFactory connectionFactory) throws SQLException {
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
                    "CREATE TABLE IF NOT EXISTS store_hours (" +
                    "owner_user_id INTEGER NOT NULL, day_of_week INTEGER NOT NULL " +
                    "CHECK(day_of_week BETWEEN 1 AND 7), " +
                    "is_open INTEGER NOT NULL CHECK(is_open IN (0, 1)), " +
                    "opening_time TEXT NOT NULL, closing_time TEXT NOT NULL, " +
                    "PRIMARY KEY(owner_user_id, day_of_week))");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS employee_time_punches (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, owner_user_id INTEGER NOT NULL, " +
                    "employee_name TEXT NOT NULL, entry_time TEXT NOT NULL, exit_time TEXT)");
            statement.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_time_punches_owner_entry " +
                    "ON employee_time_punches(owner_user_id, entry_time)");
            statement.executeUpdate(
                    "CREATE UNIQUE INDEX IF NOT EXISTS idx_time_punches_open_employee " +
                    "ON employee_time_punches(owner_user_id, lower(employee_name)) " +
                    "WHERE exit_time IS NULL");
        }
    }

    @Override
    public void ensureDefaultHours(long userId) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT OR IGNORE INTO store_hours " +
                     "(owner_user_id, day_of_week, is_open, opening_time, closing_time) " +
                     "VALUES (?, ?, ?, ?, ?)")) {
            for (int day = 1; day <= 7; day++) {
                boolean open = day <= 6;
                LocalTime opening = LocalTime.of(9, 0);
                LocalTime closing = day == 6
                        ? LocalTime.of(13, 0)
                        : LocalTime.of(18, 0);
                statement.setLong(1, userId);
                statement.setInt(2, day);
                statement.setInt(3, open ? 1 : 0);
                statement.setString(4, opening.format(TIME_FORMAT));
                statement.setString(5, closing.format(TIME_FORMAT));
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    @Override
    public List<StoreHours> findHours(long userId) throws SQLException {
        List<StoreHours> hours = new ArrayList<>();
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT day_of_week, is_open, opening_time, closing_time " +
                     "FROM store_hours WHERE owner_user_id = ? ORDER BY day_of_week")) {
            statement.setLong(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    hours.add(new StoreHours(
                            rows.getInt("day_of_week"),
                            rows.getInt("is_open") == 1,
                            LocalTime.parse(rows.getString("opening_time")),
                            LocalTime.parse(rows.getString("closing_time"))));
                }
            }
        }
        return hours;
    }

    @Override
    public void saveHours(long userId, int day, boolean open,
                          LocalTime opening, LocalTime closing) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE store_hours SET is_open = ?, opening_time = ?, closing_time = ? " +
                     "WHERE owner_user_id = ? AND day_of_week = ?")) {
            statement.setInt(1, open ? 1 : 0);
            statement.setString(2, opening.format(TIME_FORMAT));
            statement.setString(3, closing.format(TIME_FORMAT));
            statement.setLong(4, userId);
            statement.setInt(5, day);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("O horário do dia selecionado não foi encontrado.");
            }
        }
    }

    @Override
    public boolean clockIn(long userId, String employeeName,
                           LocalDateTime entryTime) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO employee_time_punches " +
                     "(owner_user_id, employee_name, entry_time) VALUES (?, ?, ?)")) {
            statement.setLong(1, userId);
            statement.setString(2, employeeName);
            statement.setString(3, entryTime.format(DATE_TIME_FORMAT));
            statement.executeUpdate();
            return true;
        } catch (SQLException ex) {
            if (ex.getMessage() != null
                    && ex.getMessage().contains("idx_time_punches_open_employee")) {
                return false;
            }
            throw ex;
        }
    }

    @Override
    public boolean clockOut(long userId, String employeeName,
                            LocalDateTime exitTime) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE employee_time_punches SET exit_time = ? WHERE id = (" +
                     "SELECT id FROM employee_time_punches " +
                     "WHERE owner_user_id = ? AND employee_name = ? COLLATE NOCASE " +
                     "AND exit_time IS NULL " +
                     "ORDER BY entry_time DESC, id DESC LIMIT 1)")) {
            statement.setString(1, exitTime.format(DATE_TIME_FORMAT));
            statement.setLong(2, userId);
            statement.setString(3, employeeName);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public List<TimePunch> findTimePunches(long userId) throws SQLException {
        List<TimePunch> punches = new ArrayList<>();
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT employee_name, entry_time, exit_time " +
                     "FROM employee_time_punches WHERE owner_user_id = ? " +
                     "ORDER BY entry_time DESC, id DESC LIMIT 200")) {
            statement.setLong(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    String exitTime = rows.getString("exit_time");
                    punches.add(new TimePunch(
                            rows.getString("employee_name"),
                            LocalDateTime.parse(
                                    rows.getString("entry_time"),
                                    DATE_TIME_FORMAT),
                            exitTime == null
                                    ? null
                                    : LocalDateTime.parse(exitTime, DATE_TIME_FORMAT)));
                }
            }
        }
        return punches;
    }
}
