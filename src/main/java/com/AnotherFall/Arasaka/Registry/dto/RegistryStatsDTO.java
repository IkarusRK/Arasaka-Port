package com.AnotherFall.Arasaka.Registry.dto;

import java.util.Map;

public record RegistryStatsDTO(
        long totalAtivos,
        long nivelRestrito,
        Map<String, Long> porFabricante,
        Map<String, Long> porNivel
) {
}
