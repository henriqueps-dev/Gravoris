package br.com.gravoris.loader;

import br.com.gravoris.model.Cliente;
import br.com.gravoris.model.Perfil;
import br.com.gravoris.repository.ClienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Garante que exista um usuário administrador ao iniciar a aplicação.
 * Email e senha vêm de gravoris.admin.email / gravoris.admin.password
 * (ou das variáveis de ambiente GRAVORIS_ADMIN_EMAIL / GRAVORIS_ADMIN_PASSWORD).
 */
@Component
public class AdminLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminLoader.class);

    private final ClienteRepository clienteRepository;
    private final String email;
    private final String senha;

    public AdminLoader(ClienteRepository clienteRepository,
                       @Value("${gravoris.admin.email}") String email,
                       @Value("${gravoris.admin.password}") String senha) {
        this.clienteRepository = clienteRepository;
        this.email = email.trim().toLowerCase();
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        clienteRepository.findByEmail(email).ifPresentOrElse(existente -> {
            if (!existente.isAdmin()) {
                existente.setPerfil(Perfil.ADMIN);
                clienteRepository.save(existente);
                log.info("Usuário {} promovido a ADMIN", email);
            }
        }, () -> {
            Cliente admin = Cliente.builder()
                    .nome("Administrador")
                    .email(email)
                    .senha(new BCryptPasswordEncoder().encode(senha))
                    .cpf("00000000000")
                    .ativo(true)
                    .perfil(Perfil.ADMIN)
                    .build();
            clienteRepository.save(admin);
            log.info("Usuário administrador criado: {}", email);
        });
    }
}
