package com.AnotherFall.Arasaka.Registry;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HwidGeneratorTest {

    @Test
    void gerar_ComModeloValido_GeraHwidValidoNoFormatoEsperado() {
        String hwid = HwidGenerator.gerar("Kusanagi-7", CriadoraSOC.ARASAKA);

        assertTrue(HwidGenerator.validar(hwid), "HWID gerado deveria ser válido: " + hwid);
    }

    @Test
    void gerar_ComModeloVazioOuNulo_NaoGeraZeroColidido() {
        String hwid1 = HwidGenerator.gerar("", CriadoraSOC.MILITECH);
        String hwid2 = HwidGenerator.gerar(null, CriadoraSOC.BIOTECH);

        assertNotEquals("0000-0000-0000-0000-00", hwid1);
        assertNotEquals("0000-0000-0000-0000-00", hwid2);
        assertTrue(HwidGenerator.validar(hwid1));
        assertTrue(HwidGenerator.validar(hwid2));
    }

    @Test
    void validar_ComDigitoAdulteradoOuFormatoInvalido_RetornaFalse() {
        String hwid = HwidGenerator.gerar("Chimera-X", CriadoraSOC.HYDRA);
        char ultimo = hwid.charAt(hwid.length() - 1);
        char adulterado = (ultimo == 'F') ? '0' : 'F';
        String hwidInvalido = hwid.substring(0, hwid.length() - 1) + adulterado;

        assertFalse(HwidGenerator.validar(hwidInvalido));
        assertFalse(HwidGenerator.validar("INVALIDO"));
        assertFalse(HwidGenerator.validar(null));
    }
}
