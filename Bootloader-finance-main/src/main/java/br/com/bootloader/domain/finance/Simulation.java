package br.com.bootloader.domain.finance;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa o resultado completo de uma simulação financeira.
 */
public final class Simulation {

    private final LocalDateTime date;
    private final String scenario;
    private final double initial;
    private final double monthly;
    private final double rate;
    private final double inflation;
    private final int months;
    private final double invested;
    private final double balance;
    private final double interest;
    private final double realBalance;
    private final double totalReturn;
    private final List<Double> balances;
    private final List<Double> investments;

    /**
     * Cria uma simulação financeira completa.
     */
    public Simulation(LocalDateTime date, String scenario, double initial, double monthly,
                      double rate, double inflation, int months, double invested,
                      double balance, double interest, double realBalance, double totalReturn,
                      List<Double> balances, List<Double> investments) {
        if (date == null) {
            throw new IllegalArgumentException("A data da simulação não pode ser nula.");
        }
        if (scenario == null) {
            throw new IllegalArgumentException("O cenário da simulação não pode ser nulo.");
        }
        if (balances == null || investments == null) {
            throw new IllegalArgumentException("As séries da simulação não podem ser nulas.");
        }
        this.date = date;
        this.scenario = scenario;
        this.initial = initial;
        this.monthly = monthly;
        this.rate = rate;
        this.inflation = inflation;
        this.months = months;
        this.invested = invested;
        this.balance = balance;
        this.interest = interest;
        this.realBalance = realBalance;
        this.totalReturn = totalReturn;
        this.balances = Collections.unmodifiableList(new ArrayList<>(balances));
        this.investments = Collections.unmodifiableList(new ArrayList<>(investments));
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getScenario() {
        return scenario;
    }

    public double getInitial() {
        return initial;
    }

    public double getMonthly() {
        return monthly;
    }

    public double getRate() {
        return rate;
    }

    public double getInflation() {
        return inflation;
    }

    public int getMonths() {
        return months;
    }

    public double getInvested() {
        return invested;
    }

    public double getBalance() {
        return balance;
    }

    public double getInterest() {
        return interest;
    }

    public double getRealBalance() {
        return realBalance;
    }

    public double getTotalReturn() {
        return totalReturn;
    }

    /**
     * Obtém os saldos mensais em uma lista somente leitura.
     *
     * @return série de saldos
     */
    public List<Double> getBalances() {
        return balances;
    }

    /**
     * Obtém os totais investidos mensalmente em uma lista somente leitura.
     *
     * @return série de valores investidos
     */
    public List<Double> getInvestments() {
        return investments;
    }
}
