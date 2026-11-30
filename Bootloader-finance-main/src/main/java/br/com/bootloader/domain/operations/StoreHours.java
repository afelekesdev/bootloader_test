package br.com.bootloader.domain.operations;

import java.time.LocalTime;

/**
 * Representa os horários de funcionamento de um dia da semana.
 */
public final class StoreHours {

    private final int dayOfWeek;
    private final boolean open;
    private final LocalTime openingTime;
    private final LocalTime closingTime;

    /**
     * Cria os horários de funcionamento de um dia.
     *
     * @param dayOfWeek dia da semana entre 1 e 7
     * @param open indica se a loja abre nesse dia
     * @param openingTime horário de abertura
     * @param closingTime horário de fechamento
     */
    public StoreHours(int dayOfWeek, boolean open, LocalTime openingTime, LocalTime closingTime) {
        if (dayOfWeek < 1 || dayOfWeek > 7) {
            throw new IllegalArgumentException("O dia da semana deve estar entre 1 e 7.");
        }
        if (openingTime == null || closingTime == null) {
            throw new IllegalArgumentException("Os horários de abertura e fechamento são obrigatórios.");
        }
        if (open && !closingTime.isAfter(openingTime)) {
            throw new IllegalArgumentException("O fechamento deve ser depois da abertura.");
        }
        this.dayOfWeek = dayOfWeek;
        this.open = open;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public boolean isOpen() {
        return open;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }
}
