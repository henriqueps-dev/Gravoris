package br.com.gravoris.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

/** Campos opcionais: só os enviados são alterados. */
public record AtualizarProdutoRequest(
        @DecimalMin("0") BigDecimal price,
        @Min(0) Integer stock,
        Boolean ativo
) {
}
