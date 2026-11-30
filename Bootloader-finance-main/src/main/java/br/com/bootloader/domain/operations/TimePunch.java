package br.com.bootloader.domain.operations;

import java.time.LocalDateTime;

/**
 * Representa um registro de entrada e, quando existente, saída de funcionário.
 */
public final class TimePunch {

    private final String employeeName;
    private final LocalDateTime entryTime;
    private final LocalDateTime exitTime;

    /**
     * Cria um registro de ponto.
     *
     * @param employeeName nome do funcionário
     * @param entryTime data e hora da entrada
     * @param exitTime data e hora da saída, ou {@code null} se estiver pendente
     */
    public TimePunch(String employeeName, LocalDateTime entryTime, LocalDateTime exitTime) {
        if (employeeName == null || employeeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do funcionário.");
        }
        if (employeeName.trim().length() > 80) {
            throw new IllegalArgumentException("O nome do funcionário deve ter até 80 caracteres.");
        }
        if (entryTime == null) {
            throw new IllegalArgumentException("A entrada do funcionário é obrigatória.");
        }
        if (exitTime != null && exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("A saída não pode ser anterior à entrada.");
        }

        this.employeeName = employeeName.trim();
        this.entryTime = entryTime;
        this.exitTime = exitTime;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    /**
     * Indica se o registro ainda aguarda a saída do funcionário.
     *
     * @return {@code true} quando não houver saída registrada
     */
    public boolean isOpen() {
        return exitTime == null;
    }
}
