package br.com.bootloader.application.finance;

/**
 * Calcula o impacto mensal e anual de contratações ou demissões.
 */
public final class StaffingCalculator {

    /**
     * Resultado completo do cálculo da equipe.
     */
    public record Result(double benefit, double cost, double oneTimeTotal,
                         double monthlyImpact, double firstYearImpact) {}

    /**
     * Calcula o impacto estimado para contratação ou demissão.
     */
    public Result calculate(int employeeCount, double salary,
                            double employerCostsPercent, double estimatedRevenue,
                            double oneTimeCost, boolean hiring) {
        if (employeeCount < 1 || employeeCount > 100_000) {
            throw new IllegalArgumentException(
                    "A quantidade deve estar entre 1 e 100.000 empregados.");
        }
        if (!Double.isFinite(salary) || !Double.isFinite(employerCostsPercent)
                || !Double.isFinite(estimatedRevenue) || !Double.isFinite(oneTimeCost)
                || salary < 0 || employerCostsPercent < 0
                || estimatedRevenue < 0 || oneTimeCost < 0) {
            throw new IllegalArgumentException(
                    "Informe valores numéricos válidos e não negativos.");
        }

        double payrollPerEmployee = salary * (1 + employerCostsPercent / 100);
        double payroll = payrollPerEmployee * employeeCount;
        double revenue = estimatedRevenue * employeeCount;
        double oneTimeTotal = oneTimeCost * employeeCount;
        double benefit = hiring ? revenue : payroll;
        double cost = hiring ? payroll : revenue;
        double monthlyImpact = benefit - cost;
        double firstYearImpact = monthlyImpact * 12 - oneTimeTotal;

        if (!Double.isFinite(benefit) || !Double.isFinite(cost)
                || !Double.isFinite(monthlyImpact) || !Double.isFinite(firstYearImpact)) {
            throw new IllegalArgumentException(
                    "Os valores informados são grandes demais para calcular.");
        }
        return new Result(benefit, cost, oneTimeTotal,
                monthlyImpact, firstYearImpact);
    }
}
