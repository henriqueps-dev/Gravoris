package br.com.gravoris.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Guarda em memória os tokens de sessão emitidos no login.
 * Reiniciar o backend invalida todas as sessões.
 */
@Service
public class TokenService {

    private static final Duration VALIDADE = Duration.ofHours(12);

    private record Sessao(Long clienteId, Instant expiraEm) {
    }

    private final Map<String, Sessao> sessoes = new ConcurrentHashMap<>();

    public String emitir(Long clienteId) {
        String token = UUID.randomUUID().toString();
        sessoes.put(token, new Sessao(clienteId, Instant.now().plus(VALIDADE)));
        return token;
    }

    public Optional<Long> validar(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        Sessao sessao = sessoes.get(token);
        if (sessao == null) {
            return Optional.empty();
        }
        if (Instant.now().isAfter(sessao.expiraEm())) {
            sessoes.remove(token);
            return Optional.empty();
        }
        return Optional.of(sessao.clienteId());
    }

    public void revogarTodas(Long clienteId) {
        sessoes.values().removeIf(s -> s.clienteId().equals(clienteId));
    }
}
