package com.AnotherFall.Arasaka.Registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.AnotherFall.Arasaka.Exception.ResourceNotFoundException;
import com.AnotherFall.Arasaka.Registry.dto.CidadaoRequestDTO;
import com.AnotherFall.Arasaka.Registry.dto.CidadaoResponseDTO;
import com.AnotherFall.Arasaka.Registry.dto.RegistryStatsDTO;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CidadaoServiceTest {

    @Autowired
    private CidadaoService cidadaoService;

    @Autowired
    private CidadaoRepository cidadaoRepository;

    @BeforeEach
    void limparBanco() {
        cidadaoRepository.deleteAll();
    }

    @Test
    void registrarEAtualizar_PreservaHwidEAtualizaCampos() {
        CidadaoResponseDTO criado = cidadaoService.registrar(new CidadaoRequestDTO(
                "Motoko Kusanagi",
                31,
                "Arasaka Mk.IX",
                CriadoraSOC.ARASAKA,
                Classe.HACKER,
                NivelAcesso.MILITAR,
                null
        ));

        assertTrue(HwidGenerator.validar(criado.hwidSoc()));

        CidadaoResponseDTO atualizado = cidadaoService.atualizar(criado.id(), new CidadaoRequestDTO(
                "Major Motoko",
                32,
                "Arasaka Mk.X",
                CriadoraSOC.ARASAKA,
                Classe.EXECUTIVA,
                NivelAcesso.REALEZA,
                "https://example.com/avatar.png"
        ));

        assertEquals(criado.hwidSoc(), atualizado.hwidSoc());
        assertEquals("Major Motoko", atualizado.nome());
        assertEquals(Classe.EXECUTIVA, atualizado.classe());
        assertEquals(NivelAcesso.REALEZA, atualizado.nivelAcesso());
    }

    @Test
    void buscarPorNomeOuHwid_ComNomesDuplicados_RetornaTodosSemExcecao() {
        cidadaoService.registrar(new CidadaoRequestDTO(
                "V", 27, "Kiroshi v1", CriadoraSOC.KANGTOO, Classe.HACKER, NivelAcesso.PUBLICO, null));
        cidadaoService.registrar(new CidadaoRequestDTO(
                "V", 28, "Militech v2", CriadoraSOC.MILITECH, Classe.MILITAR, NivelAcesso.EMPRESARIAL, null));

        List<CidadaoResponseDTO> encontrados = cidadaoService.buscarPorNomeOuHwid("V");
        assertEquals(2, encontrados.size());
    }

    @Test
    void obterEstatisticas_CalculaTotaisCorretamente() {
        cidadaoService.registrar(new CidadaoRequestDTO(
                "Ativo 1", 25, "Model A", CriadoraSOC.ARASAKA, Classe.MILITAR, NivelAcesso.MILITAR, null));
        cidadaoService.registrar(new CidadaoRequestDTO(
                "Ativo 2", 30, "Model B", CriadoraSOC.BIOTECH, Classe.CIVIL, NivelAcesso.PUBLICO, null));

        RegistryStatsDTO stats = cidadaoService.obterEstatisticas();
        assertEquals(2, stats.totalAtivos());
        assertEquals(1, stats.nivelRestrito());
        assertEquals(1L, stats.porFabricante().get("ARASAKA"));
        assertEquals(1L, stats.porFabricante().get("BIOTECH"));
    }

    @Test
    void deletar_QuandoInexistente_LancaResourceNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> cidadaoService.deletar(99999L));
    }
}
