package br.com.gravoris.dto;

import jakarta.validation.constraints.NotBlank;

public record AtualizarStatusRequest(@NotBlank String status) {
}
