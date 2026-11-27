package br.com.gravoris.dto;

import java.math.BigDecimal;

public record AdminProdutoResponse(
        Long id,
        String name,
        String brand,
        String model,
        BigDecimal price,
        int year,
        int stock,
        String imageUrl,
        boolean ativo
) {
}
