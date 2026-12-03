package com.AnotherFall.Arasaka.Controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.AnotherFall.Arasaka.Registry.CidadaoRepository;
import com.AnotherFall.Arasaka.Registry.CidadaoService;
import com.AnotherFall.Arasaka.Registry.Classe;
import com.AnotherFall.Arasaka.Registry.CriadoraSOC;
import com.AnotherFall.Arasaka.Registry.NivelAcesso;
import com.AnotherFall.Arasaka.Registry.dto.CidadaoRequestDTO;
import com.AnotherFall.Arasaka.Registry.dto.CidadaoResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CidadaoControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CidadaoRepository cidadaoRepository;

    @Autowired
    private CidadaoService cidadaoService;

    @BeforeEach
    void limpar() {
        cidadaoRepository.deleteAll();
    }

    @Test
    void registroPublico_ComDadosValidosECsrf_Retorna201SemExporPassword() throws Exception {
        CidadaoRequestDTO payload = new CidadaoRequestDTO(
                "Lucy",
                24,
                "Monowire Deck v2",
                CriadoraSOC.ARASAKA,
                Classe.CONTRATO_DE_CAÇADA,
                NivelAcesso.EMPRESARIAL,
                null
        );

        mockMvc.perform(post("/cidadaos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Lucy"))
                .andExpect(jsonPath("$.classe").value("CONTRATO_DE_CAÇADA"))
                .andExpect(jsonPath("$.hwidSoc").isNotEmpty())
                .andExpect(content().string(not(containsString("password"))));
    }

    @Test
    void registroPublico_ComDadosInvalidos_Retorna400ComErrosDeCampo() throws Exception {
        CidadaoRequestDTO invalido = new CidadaoRequestDTO(
                "",
                -5,
                "",
                CriadoraSOC.ARASAKA,
                Classe.CIVIL,
                NivelAcesso.PUBLICO,
                null
        );

        mockMvc.perform(post("/cidadaos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nome").exists())
                .andExpect(jsonPath("$.fieldErrors.idade").exists())
                .andExpect(jsonPath("$.fieldErrors.modeloSoc").exists());
    }

    @Test
    void rotasAdministrativas_SemAutenticacao_SaoBloqueadas() throws Exception {
        mockMvc.perform(get("/cidadaos"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/admin").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(delete("/cidadaos/1").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fluxoAdminAutenticado_ListaAtualizaEDeletaAtivo() throws Exception {
        CidadaoResponseDTO criado = cidadaoService.registrar(new CidadaoRequestDTO(
                "Jackie Welles",
                30,
                "Biotech Basic",
                CriadoraSOC.BIOTECH,
                Classe.CIVIL,
                NivelAcesso.PUBLICO,
                null
        ));

        mockMvc.perform(get("/cidadaos").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Jackie Welles"));

        CidadaoRequestDTO edicao = new CidadaoRequestDTO(
                "Jackie Welles (Lenda)",
                30,
                "Arasaka Combat Pro",
                CriadoraSOC.ARASAKA,
                Classe.MILITAR,
                NivelAcesso.MILITAR,
                null
        );

        mockMvc.perform(put("/cidadaos/" + criado.id())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edicao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Jackie Welles (Lenda)"))
                .andExpect(jsonPath("$.hwidSoc").value(criado.hwidSoc()));

        mockMvc.perform(delete("/cidadaos/" + criado.id())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/cidadaos/" + criado.id()).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }
}
