package br.com.gravoris.service;

import br.com.gravoris.dto.ClienteRequest;
import br.com.gravoris.dto.LoginRequest;
import br.com.gravoris.dto.LoginResponse;
import br.com.gravoris.dto.RedefinirSenhaRequest;
import br.com.gravoris.exception.BadRequestException;
import br.com.gravoris.exception.ConflictException;
import br.com.gravoris.exception.ResourceNotFoundException;
import br.com.gravoris.exception.UnauthorizedException;
import br.com.gravoris.model.Cliente;
import br.com.gravoris.model.Perfil;
import br.com.gravoris.repository.ClienteRepository;
import br.com.gravoris.security.TokenService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço responsável pelos casos de uso de cliente.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final TokenService tokenService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ClienteService(ClienteRepository clienteRepository, TokenService tokenService) {
        this.clienteRepository = clienteRepository;
        this.tokenService = tokenService;
    }

    @Transactional
    public Cliente salvar(ClienteRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new BadRequestException("Senha obrigatória");
        }

        clienteRepository.findByEmail(request.email())
                .ifPresent(cliente -> {
                    throw new ConflictException("Email já cadastrado");
                });

        clienteRepository.findByCpf(request.cpf())
                .ifPresent(cliente -> {
                    throw new ConflictException("CPF já cadastrado");
                });

        Cliente cliente = Cliente.builder()
                .nome(request.name())
                .email(request.email())
                .senha(passwordEncoder.encode(request.password()))
                .telefone(request.phone())
                .cpf(request.cpf())
                .ativo(true)
                .build();

        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente alterar(Long id, ClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));

        if (!cliente.getEmail().equals(request.email())) {
            clienteRepository.findByEmail(request.email())
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(id)) {
                            throw new ConflictException("Email já cadastrado");
                        }
                    });
        }

        if (!cliente.getCpf().equals(request.cpf())) {
            clienteRepository.findByCpf(request.cpf())
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(id)) {
                            throw new ConflictException("CPF já cadastrado");
                        }
                    });
        }

        cliente.setNome(request.name());
        cliente.setEmail(request.email());
        cliente.setTelefone(request.phone());
        cliente.setCpf(request.cpf());
        return clienteRepository.save(cliente);
    }

    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
    }

    public LoginResponse login(LoginRequest request) {
        Cliente cliente = clienteRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Email ou senha incorretos"));

        if (!passwordEncoder.matches(request.password(), cliente.getSenha())) {
            throw new UnauthorizedException("Email ou senha incorretos");
        }

        if (!cliente.isAtivo()) {
            throw new UnauthorizedException("Conta desativada");
        }

        String token = tokenService.emitir(cliente.getId());
        Perfil perfil = cliente.getPerfil() != null ? cliente.getPerfil() : Perfil.CLIENTE;
        return new LoginResponse(cliente.getId(), cliente.getNome(), cliente.getEmail(), token, perfil.name());
    }

    @Transactional
    public void redefinirSenha(RedefinirSenhaRequest request) {
        Cliente cliente = clienteRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
        // A redefinição não confirma a identidade de quem pede, então não vale para administradores.
        if (cliente.isAdmin()) {
            throw new BadRequestException("A senha do administrador não pode ser redefinida por aqui");
        }
        cliente.setSenha(passwordEncoder.encode(request.newPassword()));
        clienteRepository.save(cliente);
        tokenService.revogarTodas(cliente.getId());
    }
}
