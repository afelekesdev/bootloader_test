package br.com.bootloader.infrastructure.persistence.sqlite;

import br.com.bootloader.application.finance.SimulationRepository;
import br.com.bootloader.domain.finance.Simulation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementação SQLite do repositório de simulações financeiras.
 */
public final class SqliteSimulationRepository implements SimulationRepository {

    private final SqliteConnectionFactory connectionFactory;

    /**
     * Cria o repositório e garante que as tabelas necessárias existam.
     *
     * @param connectionFactory fábrica de conexões SQLite
     * @throws SQLException quando o esquema não puder ser inicializado
     */
    public SqliteSimulationRepository(SqliteConnectionFactory connectionFactory) throws SQLException {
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
                    "CREATE TABLE IF NOT EXISTS simulations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "owner_user_id INTEGER, " +
                    "date TEXT NOT NULL, scenario TEXT NOT NULL, initial_value REAL NOT NULL, " +
                    "monthly_value REAL NOT NULL, rate REAL NOT NULL, inflation REAL NOT NULL, " +
                    "months INTEGER NOT NULL, invested REAL NOT NULL, balance REAL NOT NULL, " +
                    "interest REAL NOT NULL, real_balance REAL NOT NULL, total_return REAL NOT NULL)");

            boolean hasOwnerColumn = false;
            try (ResultSet columns = statement.executeQuery("PRAGMA table_info(simulations)")) {
                while (columns.next()) {
                    if ("owner_user_id".equals(columns.getString("name"))) {
                        hasOwnerColumn = true;
                        break;
                    }
                }
            }
            if (!hasOwnerColumn) {
                statement.executeUpdate("ALTER TABLE simulations ADD COLUMN owner_user_id INTEGER");
            }

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS projection_points (" +
                    "simulation_id INTEGER NOT NULL, month INTEGER NOT NULL, " +
                    "invested REAL NOT NULL, balance REAL NOT NULL, " +
                    "FOREIGN KEY(simulation_id) REFERENCES simulations(id) ON DELETE CASCADE)");
            statement.executeUpdate("PRAGMA foreign_keys = ON");
            statement.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_projection_simulation " +
                    "ON projection_points(simulation_id)");
            statement.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_simulations_owner " +
                    "ON simulations(owner_user_id)");
        }
    }

    @Override
    public void insert(Simulation simulation, long userId) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO simulations " +
                     "(owner_user_id, date, scenario, initial_value, monthly_value, rate, inflation, " +
                     "months, invested, balance, interest, real_balance, total_return) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            connection.setAutoCommit(false);
            statement.setLong(1, userId);
            statement.setString(2, simulation.getDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            statement.setString(3, simulation.getScenario());
            statement.setDouble(4, simulation.getInitial());
            statement.setDouble(5, simulation.getMonthly());
            statement.setDouble(6, simulation.getRate());
            statement.setDouble(7, simulation.getInflation());
            statement.setInt(8, simulation.getMonths());
            statement.setDouble(9, simulation.getInvested());
            statement.setDouble(10, simulation.getBalance());
            statement.setDouble(11, simulation.getInterest());
            statement.setDouble(12, simulation.getRealBalance());
            statement.setDouble(13, simulation.getTotalReturn());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Não foi possível obter o identificador da simulação.");
                }
                long simulationId = keys.getLong(1);

                try (PreparedStatement pointStatement = connection.prepareStatement(
                        "INSERT INTO projection_points (simulation_id, month, invested, balance) " +
                        "VALUES (?, ?, ?, ?)")) {
                    for (int month = 0; month < simulation.getBalances().size(); month++) {
                        pointStatement.setLong(1, simulationId);
                        pointStatement.setInt(2, month);
                        pointStatement.setDouble(3, simulation.getInvestments().get(month));
                        pointStatement.setDouble(4, simulation.getBalances().get(month));
                        pointStatement.addBatch();
                    }
                    pointStatement.executeBatch();
                }
            }
            connection.commit();
        } catch (SQLException ex) {
            throw ex;
        }
    }

    @Override
    public List<Simulation> findAll(long userId) throws SQLException {
        List<Simulation> simulations = new ArrayList<>();
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM simulations WHERE owner_user_id = ? " +
                     "ORDER BY date DESC, id DESC")) {
            statement.setLong(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    long simulationId = rows.getLong("id");
                    List<Double> balances = new ArrayList<>();
                    List<Double> investments = new ArrayList<>();

                    try (PreparedStatement pointsStatement = connection.prepareStatement(
                            "SELECT month, invested, balance FROM projection_points " +
                            "WHERE simulation_id = ? ORDER BY month")) {
                        pointsStatement.setLong(1, simulationId);
                        try (ResultSet points = pointsStatement.executeQuery()) {
                            while (points.next()) {
                                investments.add(points.getDouble("invested"));
                                balances.add(points.getDouble("balance"));
                            }
                        }
                    }

                    if (balances.isEmpty()) {
                        balances.add(rows.getDouble("balance"));
                        investments.add(rows.getDouble("invested"));
                    }

                    simulations.add(new Simulation(
                            LocalDateTime.parse(
                                    rows.getString("date"),
                                    DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                            rows.getString("scenario"),
                            rows.getDouble("initial_value"),
                            rows.getDouble("monthly_value"),
                            rows.getDouble("rate"),
                            rows.getDouble("inflation"),
                            rows.getInt("months"),
                            rows.getDouble("invested"),
                            rows.getDouble("balance"),
                            rows.getDouble("interest"),
                            rows.getDouble("real_balance"),
                            rows.getDouble("total_return"),
                            balances,
                            investments));
                }
            }
        }
        return simulations;
    }

    @Override
    public void clear(long userId) throws SQLException {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement points = connection.prepareStatement(
                     "DELETE FROM projection_points WHERE simulation_id IN " +
                     "(SELECT id FROM simulations WHERE owner_user_id = ?)");
             PreparedStatement simulations = connection.prepareStatement(
                     "DELETE FROM simulations WHERE owner_user_id = ?")) {
            connection.setAutoCommit(false);
            points.setLong(1, userId);
            points.executeUpdate();
            simulations.setLong(1, userId);
            simulations.executeUpdate();
            connection.commit();
        }
    }
}
