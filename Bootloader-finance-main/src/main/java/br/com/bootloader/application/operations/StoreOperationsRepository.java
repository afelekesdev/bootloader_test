package br.com.bootloader.application.operations;

import br.com.bootloader.domain.operations.StoreHours;
import br.com.bootloader.domain.operations.TimePunch;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Contrato de persistência dos horários da loja e dos registros de ponto.
 */
public interface StoreOperationsRepository {

    /**
     * Garante os horários padrão dos sete dias para o usuário.
     *
     * @param userId identificador do proprietário
     * @throws SQLException quando os horários não puderem ser criados
     */
    void ensureDefaultHours(long userId) throws SQLException;

    /**
     * Lista os horários configurados do usuário.
     *
     * @param userId identificador do proprietário
     * @return horários ordenados pelo dia da semana
     * @throws SQLException quando a consulta não puder ser executada
     */
    List<StoreHours> findHours(long userId) throws SQLException;

    /**
     * Atualiza o horário de um dia específico.
     *
     * @param userId identificador do proprietário
     * @param day dia da semana
     * @param open indica se a loja abre nesse dia
     * @param opening horário de abertura
     * @param closing horário de fechamento
     * @throws SQLException quando o horário não puder ser salvo
     */
    void saveHours(long userId, int day, boolean open,
                   LocalTime opening, LocalTime closing) throws SQLException;

    /**
     * Registra uma entrada de funcionário.
     *
     * @param userId identificador do proprietário
     * @param employeeName nome do funcionário
     * @param entryTime data e hora da entrada
     * @return {@code true} quando o registro foi criado
     * @throws SQLException quando a operação não puder ser concluída
     */
    boolean clockIn(long userId, String employeeName, LocalDateTime entryTime) throws SQLException;

    /**
     * Registra a saída mais recente pendente do funcionário.
     *
     * @param userId identificador do proprietário
     * @param employeeName nome do funcionário
     * @param exitTime data e hora da saída
     * @return {@code true} quando houver uma entrada pendente
     * @throws SQLException quando a operação não puder ser concluída
     */
    boolean clockOut(long userId, String employeeName, LocalDateTime exitTime) throws SQLException;

    /**
     * Lista os registros recentes de ponto do usuário.
     *
     * @param userId identificador do proprietário
     * @return até os 200 registros mais recentes
     * @throws SQLException quando a consulta não puder ser executada
     */
    List<TimePunch> findTimePunches(long userId) throws SQLException;
}
