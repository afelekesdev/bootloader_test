package br.com.bootloader.application.finance;

import br.com.bootloader.domain.finance.Simulation;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de persistência do histórico de simulações financeiras.
 */
public interface SimulationRepository {

    /**
     * Persiste uma simulação e todos os seus pontos mensais.
     *
     * @param simulation simulação calculada
     * @param userId identificador do proprietário
     * @throws SQLException quando a operação não puder ser concluída
     */
    void insert(Simulation simulation, long userId) throws SQLException;

    /**
     * Lista as simulações pertencentes ao usuário.
     *
     * @param userId identificador do proprietário
     * @return simulações encontradas
     * @throws SQLException quando a consulta não puder ser executada
     */
    List<Simulation> findAll(long userId) throws SQLException;

    /**
     * Remove todas as simulações pertencentes ao usuário.
     *
     * @param userId identificador do proprietário
     * @throws SQLException quando a operação não puder ser concluída
     */
    void clear(long userId) throws SQLException;
}
