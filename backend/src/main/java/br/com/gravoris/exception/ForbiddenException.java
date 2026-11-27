package br.com.gravoris.exception;

/**
 * Exceção para usuários autenticados sem permissão para o recurso.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
