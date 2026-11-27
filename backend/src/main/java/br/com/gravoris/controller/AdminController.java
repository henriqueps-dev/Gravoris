package br.com.gravoris.controller;

import br.com.gravoris.dto.*;
import br.com.gravoris.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints do painel administrativo. Protegidos pelo AdminInterceptor.
 */
@RestController
@RequestMapping(value = "/api/admin", produces = MediaType.APPLICATION_JSON_VALUE)
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/resumo")
    public ResponseEntity<AdminResumoResponse> resumo() {
        return ResponseEntity.ok(adminService.resumo());
    }

    @GetMapping("/clientes")
    public ResponseEntity<List<AdminClienteResponse>> clientes() {
        return ResponseEntity.ok(adminService.listarClientes());
    }

    @PatchMapping("/clientes/{id}/ativo")
    public ResponseEntity<Void> alterarAtivo(@PathVariable Long id, @RequestParam boolean valor) {
        adminService.alterarAtivo(id, valor);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pedidos")
    public ResponseEntity<List<AdminPedidoResponse>> pedidos() {
        return ResponseEntity.ok(adminService.listarPedidos());
    }

    @PatchMapping("/pedidos/{id}/status")
    public ResponseEntity<AdminPedidoResponse> atualizarStatus(@PathVariable Long id,
                                                               @Valid @RequestBody AtualizarStatusRequest request) {
        return ResponseEntity.ok(adminService.atualizarStatus(id, request.status()));
    }

    @GetMapping("/produtos")
    public ResponseEntity<List<AdminProdutoResponse>> produtos() {
        return ResponseEntity.ok(adminService.listarProdutos());
    }

    @PatchMapping("/produtos/{id}")
    public ResponseEntity<AdminProdutoResponse> atualizarProduto(@PathVariable Long id,
                                                                 @Valid @RequestBody AtualizarProdutoRequest request) {
        return ResponseEntity.ok(adminService.atualizarProduto(id, request));
    }
}
