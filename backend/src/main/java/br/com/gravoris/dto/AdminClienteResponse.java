package br.com.gravoris.dto;

public record AdminClienteResponse(
        Long id,
        String name,
        String email,
        String phone,
        String cpf,
        boolean ativo,
        String role,
        long totalPedidos
) {
}
