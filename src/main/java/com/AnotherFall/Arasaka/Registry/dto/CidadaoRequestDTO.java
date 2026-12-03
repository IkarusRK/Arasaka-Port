package com.AnotherFall.Arasaka.Registry.dto;

import com.AnotherFall.Arasaka.Registry.Classe;
import com.AnotherFall.Arasaka.Registry.CriadoraSOC;
import com.AnotherFall.Arasaka.Registry.NivelAcesso;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CidadaoRequestDTO(
        @NotBlank(message = "Nome do ativo é obrigatório.")
        @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres.")
        String nome,

        @Min(value = 0, message = "Idade não pode ser negativa.")
        @Max(value = 250, message = "Idade máxima permitida é 250 anos.")
        int idade,

        @NotBlank(message = "Modelo do SOC é obrigatório.")
        @Size(max = 100, message = "Modelo do SOC deve ter no máximo 100 caracteres.")
        String modeloSoc,

        @NotNull(message = "Fabricante do SOC é obrigatório.")
        CriadoraSOC criadoraSoc,

        @NotNull(message = "Classificação social é obrigatória.")
        Classe classe,

        @NotNull(message = "Nível de acesso é obrigatório.")
        NivelAcesso nivelAcesso,

        @Size(max = 500, message = "URL do retrato deve ter no máximo 500 caracteres.")
        String caminhoFoto
) {
}
