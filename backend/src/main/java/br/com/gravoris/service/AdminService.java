package br.com.gravoris.service;

import br.com.gravoris.dto.*;
import br.com.gravoris.exception.BadRequestException;
import br.com.gravoris.exception.ResourceNotFoundException;
import br.com.gravoris.model.*;
import br.com.gravoris.repository.ClienteRepository;
import br.com.gravoris.repository.PedidoRepository;
import br.com.gravoris.repository.ProdutoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Casos de uso do painel administrativo.
 */
@Service
public class AdminService {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoService pedidoService;

    public AdminService(ClienteRepository clienteRepository, PedidoRepository pedidoRepository,
                        ProdutoRepository produtoRepository, PedidoService pedidoService) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.pedidoService = pedidoService;
    }

    @Transactional(readOnly = true)
    public AdminResumoResponse resumo() {
        List<Pedido> pedidos = pedidoRepository.findAll();
        BigDecimal faturamento = pedidos.stream()
                .filter(p -> p.getStatus() != StatusPedido.CANCELADO)
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long pendentes = pedidos.stream().filter(p -> p.getStatus() == StatusPedido.PENDENTE).count();
        long clientes = clienteRepository.findAll().stream().filter(c -> !c.isAdmin()).count();
        return new AdminResumoResponse(clientes, pedidos.size(), pendentes,
                produtoRepository.findByAtivoTrue().size(), faturamento);
    }

    @Transactional(readOnly = true)
    public List<AdminClienteResponse> listarClientes() {
        Map<Long, Long> pedidosPorCliente = pedidoRepository.findAll().stream()
                .collect(Collectors.groupingBy(p -> p.getCliente().getId(), Collectors.counting()));

        return clienteRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(c -> new AdminClienteResponse(
                        c.getId(), c.getNome(), c.getEmail(), c.getTelefone(), c.getCpf(), c.isAtivo(),
                        (c.getPerfil() != null ? c.getPerfil() : Perfil.CLIENTE).name(),
                        pedidosPorCliente.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    @Transactional
    public void alterarAtivo(Long clienteId, boolean ativo) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
        if (cliente.isAdmin()) {
            throw new BadRequestException("Não é possível desativar um administrador");
        }
        cliente.setAtivo(ativo);
        clienteRepository.save(cliente);
    }

    @Transactional(readOnly = true)
    public List<AdminPedidoResponse> listarPedidos() {
        return pedidoRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(this::toAdminPedido)
                .toList();
    }

    @Transactional
    public AdminPedidoResponse atualizarStatus(Long pedidoId, String status) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));

        StatusPedido novo;
        try {
            novo = StatusPedido.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Status inválido: " + status);
        }

        // Cancelar devolve os itens ao estoque; reabrir um cancelado volta a reservá-los.
        if (novo == StatusPedido.CANCELADO && pedido.getStatus() != StatusPedido.CANCELADO) {
            pedido.getItens().forEach(i -> i.getProduto().setEstoque(i.getProduto().getEstoque() + i.getQuantidade()));
        } else if (pedido.getStatus() == StatusPedido.CANCELADO && novo != StatusPedido.CANCELADO) {
            for (ItemPedido i : pedido.getItens()) {
                if (i.getProduto().getEstoque() < i.getQuantidade()) {
                    throw new BadRequestException("Estoque insuficiente para reabrir: " + i.getProduto().getNome());
                }
            }
            pedido.getItens().forEach(i -> i.getProduto().setEstoque(i.getProduto().getEstoque() - i.getQuantidade()));
        }

        pedido.setStatus(novo);
        return toAdminPedido(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<AdminProdutoResponse> listarProdutos() {
        return produtoRepository.findAll(Sort.by("marca", "nome")).stream()
                .map(this::toAdminProduto)
                .toList();
    }

    @Transactional
    public AdminProdutoResponse atualizarProduto(Long produtoId, AtualizarProdutoRequest request) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));
        if (request.price() != null) produto.setPreco(request.price());
        if (request.stock() != null) produto.setEstoque(request.stock());
        if (request.ativo() != null) produto.setAtivo(request.ativo());
        return toAdminProduto(produtoRepository.save(produto));
    }

    private AdminPedidoResponse toAdminPedido(Pedido pedido) {
        PedidoResponse base = pedidoService.toResponse(pedido);
        Cliente c = pedido.getCliente();
        return new AdminPedidoResponse(base.id(), c.getId(), c.getNome(), c.getEmail(),
                base.total(), base.status(), base.dataPedido(), base.itens());
    }

    private AdminProdutoResponse toAdminProduto(Produto p) {
        return new AdminProdutoResponse(p.getId(), p.getNome(), p.getMarca(), p.getModelo(), p.getPreco(),
                p.getAno(), p.getEstoque(), p.getImagemUrl(), p.isAtivo());
    }
}
