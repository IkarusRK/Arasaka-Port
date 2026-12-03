package com.AnotherFall.Arasaka.Registry.dto;

import com.AnotherFall.Arasaka.Registry.Cidadao;
import com.AnotherFall.Arasaka.Registry.Classe;
import com.AnotherFall.Arasaka.Registry.CriadoraSOC;
import com.AnotherFall.Arasaka.Registry.NivelAcesso;

public record CidadaoResponseDTO(
        Long id,
        String nome,
        int idade,
        String hwidSoc,
        String modeloSoc,
        CriadoraSOC criadoraSoc,
        Classe classe,
        NivelAcesso nivelAcesso,
        String caminhoFoto
) {
    public static CidadaoResponseDTO fromEntity(Cidadao cidadao) {
        return new CidadaoResponseDTO(
                cidadao.getId(),
                cidadao.getNome(),
                cidadao.getIdade(),
                cidadao.getHwidSoc(),
                cidadao.getModeloSoc(),
                cidadao.getCriadoraSoc(),
                cidadao.getClasse(),
                cidadao.getNivelAcesso(),
                cidadao.getCaminhoFoto()
        );
    }
}
