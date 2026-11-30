package br.com.bootloader.ui.common;

/**
 * Converte a entrada numérica exibida pela interface.
 */
public final class NumberParser {

    private NumberParser() {}

    public static double parse(String value) {
        return Double.parseDouble(value.trim().replace(",", "."));
    }
}
