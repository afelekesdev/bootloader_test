package br.com.bootloader.application.finance;

import br.com.bootloader.domain.finance.Simulation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Calcula simulações financeiras sem depender da interface gráfica.
 */
public final class SimulationCalculator {

    /**
     * Executa uma simulação com juros compostos e aportes mensais.
     */
    public Simulation calculate(double initial, double monthly, double rate,
                                int months, double inflation, String scenario) {
        if (initial < 0 || monthly < 0 || rate < 0 || inflation < 0
                || months < 1 || months > 600) {
            throw new IllegalArgumentException(
                    "Use valores não negativos e prazo entre 1 e 600 meses.");
        }
        if (scenario == null) {
            throw new IllegalArgumentException("Informe o cenário da simulação.");
        }

        double adjustedRate = rate;
        if (scenario.startsWith("Conservador")) {
            adjustedRate *= 0.80;
        }
        if (scenario.startsWith("Otimista")) {
            adjustedRate *= 1.20;
        }

        double balance = initial;
        double invested = initial;
        List<Double> balances = new ArrayList<>();
        List<Double> investments = new ArrayList<>();
        balances.add(balance);
        investments.add(invested);

        for (int i = 1; i <= months; i++) {
            balance = balance * (1 + adjustedRate) + monthly;
            invested += monthly;
            balances.add(balance);
            investments.add(invested);
        }

        double interest = balance - invested;
        double realBalance = balance / Math.pow(1 + inflation, months);
        double totalReturn = invested == 0 ? 0 : ((balance / invested) - 1) * 100;

        return new Simulation(
                LocalDateTime.now(),
                scenario,
                initial,
                monthly,
                adjustedRate,
                inflation,
                months,
                invested,
                balance,
                interest,
                realBalance,
                totalReturn,
                balances,
                investments);
    }
}
