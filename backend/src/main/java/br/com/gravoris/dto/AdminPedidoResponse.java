package br.com.gravoris.dto;

import java.math.BigDecimal;
import java.util.List;

public record AdminPedidoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        String clienteEmail,
        BigDecimal total,
        String status,
        String dataPedido,
        List<PedidoItemResponse> itens
) {
}
