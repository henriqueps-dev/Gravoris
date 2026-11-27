package br.com.gravoris.security;

import br.com.gravoris.exception.ForbiddenException;
import br.com.gravoris.exception.UnauthorizedException;
import br.com.gravoris.model.Cliente;
import br.com.gravoris.repository.ClienteRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Bloqueia /api/admin/** para quem não envia um token válido de um usuário ADMIN
 * no cabeçalho "Authorization: Bearer <token>".
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;
    private final ClienteRepository clienteRepository;

    public AdminInterceptor(TokenService tokenService, ClienteRepository clienteRepository) {
        this.tokenService = tokenService;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        String token = header != null && header.startsWith("Bearer ") ? header.substring(7).trim() : null;

        Long clienteId = tokenService.validar(token)
                .orElseThrow(() -> new UnauthorizedException("Sessão inválida ou expirada"));

        Cliente cliente = clienteRepository.findById(clienteId)
                .filter(Cliente::isAtivo)
                .orElseThrow(() -> new UnauthorizedException("Sessão inválida ou expirada"));

        if (!cliente.isAdmin()) {
            throw new ForbiddenException("Acesso restrito a administradores");
        }
        return true;
    }
}
