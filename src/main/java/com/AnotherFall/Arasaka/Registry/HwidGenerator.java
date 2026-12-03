package com.AnotherFall.Arasaka.Registry;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Map;
import java.util.regex.Pattern;

public final class HwidGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Pattern HWID_PATTERN =
            Pattern.compile("^[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{2}$");

    private static final Map<CriadoraSOC, Long> CODIGOS_FABRICANTE = Map.of(
            CriadoraSOC.ARASAKA, 8492333L,
            CriadoraSOC.MILITECH, 7483921L,
            CriadoraSOC.BIOTECH, 6813947L,
            CriadoraSOC.HYDRA, 4999541L,
            CriadoraSOC.KANGTOO, 3759023L
    );

    private HwidGenerator() {
    }

    /**
     * Gera um HWID único no formato XXXX-XXXX-XXXX-XXXX-VV em hexadecimal,
     * com dois dígitos verificadores posicionais.
     */
    public static String gerar(String modeloSoc, CriadoraSOC criadoraSoc) {
        long pesoLong = 1L;
        if (modeloSoc != null && !modeloSoc.isBlank()) {
            long sum = 0L;
            for (char c : modeloSoc.trim().toUpperCase().toCharArray()) {
                sum += c;
            }
            if (sum > 0L) {
                pesoLong = sum;
            }
        }

        BigInteger pesoModelo = BigInteger.valueOf(pesoLong);
        BigInteger codigoFabricante = BigInteger.valueOf(CODIGOS_FABRICANTE.getOrDefault(criadoraSoc, 1337991L));
        BigInteger fatorTemporal = BigInteger.valueOf(Math.max(1L, System.nanoTime()));
        BigInteger entropia = BigInteger.valueOf((SECURE_RANDOM.nextLong() & 0x7FFF_FFFF_FFFF_FFFFL) | 1L);

        BigInteger resultadoNumerico = pesoModelo
                .multiply(codigoFabricante)
                .multiply(fatorTemporal)
                .xor(entropia);

        String hexString = resultadoNumerico.toString(16).toUpperCase();
        String base16 = hexString.length() >= 16
                ? hexString.substring(hexString.length() - 16)
                : String.format("%16s", hexString).replace(' ', '0');

        String v1 = calcularValidadorHex(base16);
        String v2 = calcularValidadorHex(base16 + v1);
        String hwidCompleto = base16 + v1 + v2;

        return String.format("%s-%s-%s-%s-%s",
                hwidCompleto.substring(0, 4),
                hwidCompleto.substring(4, 8),
                hwidCompleto.substring(8, 12),
                hwidCompleto.substring(12, 16),
                hwidCompleto.substring(16, 18)
        );
    }

    /**
     * Valida o formato e os dois dígitos verificadores de um HWID gerado pelo sistema.
     */
    public static boolean validar(String hwid) {
        if (hwid == null || !HWID_PATTERN.matcher(hwid).matches()) {
            return false;
        }

        String raw = hwid.replace("-", "");
        String base16 = raw.substring(0, 16);
        String v1Esperado = calcularValidadorHex(base16);
        String v2Esperado = calcularValidadorHex(base16 + v1Esperado);

        return raw.substring(16, 17).equals(v1Esperado)
                && raw.substring(17, 18).equals(v2Esperado);
    }

    private static String calcularValidadorHex(String baseHex) {
        int soma = 0;
        for (int i = 0; i < baseHex.length(); i++) {
            int valorDoChar = Character.digit(baseHex.charAt(i), 16);
            soma += valorDoChar * (i + 1);
        }
        return Integer.toHexString(soma % 16).toUpperCase();
    }
}
