package br.com.gravoris.dto;

import java.math.BigDecimal;

public record AdminResumoResponse(
        long totalClientes,
        long totalPedidos,
        long pedidosPendentes,
        long produtosAtivos,
        BigDecimal faturamento
) {
}
