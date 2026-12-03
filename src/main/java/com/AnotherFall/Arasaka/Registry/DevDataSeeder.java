package com.AnotherFall.Arasaka.Registry;

import com.AnotherFall.Arasaka.Registry.dto.CidadaoRequestDTO;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class DevDataSeeder {

    @Bean
    CommandLineRunner seedDevAssets(CidadaoRepository repository, CidadaoService service) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            service.registrar(new CidadaoRequestDTO(
                    "Goro Takemura",
                    52,
                    "Arasaka Sandevistan Mk.IV",
                    CriadoraSOC.ARASAKA,
                    Classe.MILITAR,
                    NivelAcesso.MILITAR,
                    null
            ));
            service.registrar(new CidadaoRequestDTO(
                    "Michiko Arasaka",
                    29,
                    "Kusanagi Neural Core X9",
                    CriadoraSOC.ARASAKA,
                    Classe.EXECUTIVA,
                    NivelAcesso.REALEZA,
                    null
            ));
            service.registrar(new CidadaoRequestDTO(
                    "Lucy Kushinada",
                    23,
                    "NetWatch Daemon Deck v3",
                    CriadoraSOC.KANGTOO,
                    Classe.HACKER,
                    NivelAcesso.EMPRESARIAL,
                    null
            ));
            service.registrar(new CidadaoRequestDTO(
                    "David Martinez",
                    19,
                    "Militech Apogee Prototype",
                    CriadoraSOC.MILITECH,
                    Classe.PROCURADO,
                    NivelAcesso.PUBLICO,
                    null
            ));
        };
    }
}
