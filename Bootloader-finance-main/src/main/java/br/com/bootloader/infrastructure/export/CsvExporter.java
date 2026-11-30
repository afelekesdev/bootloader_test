package br.com.bootloader.infrastructure.export;

import br.com.bootloader.domain.finance.Simulation;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Exporta a série mensal de uma simulação para CSV.
 */
public final class CsvExporter {

    /**
     * Escreve o arquivo no mesmo formato usado pela aplicação original.
     */
    public void export(Simulation simulation, File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.println("mes,valor_investido,saldo_projetado");
            for (int i = 0; i < simulation.getBalances().size(); i++) {
                writer.printf(
                        Locale.US,
                        "%d,%.2f,%.2f%n",
                        i,
                        simulation.getInvestments().get(i),
                        simulation.getBalances().get(i));
            }
        }
    }
}
