package com.AnotherFall.Arasaka.Registry;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CidadaoRepository extends JpaRepository<Cidadao, Long> {

    List<Cidadao> findByClasseOrNivelAcesso(Classe classe, NivelAcesso nivelAcesso);

    List<Cidadao> findByClasse(Classe classe);

    List<Cidadao> findByNivelAcesso(NivelAcesso nivelAcesso);

    List<Cidadao> findByNomeContainingIgnoreCaseOrHwidSocIgnoreCase(String nome, String hwidSoc);

    Optional<Cidadao> findByHwidSoc(String hwidSoc);

    boolean existsByHwidSoc(String hwidSoc);
}
