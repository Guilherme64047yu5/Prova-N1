package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.repository.PedidoRepository;
import com.ecommerce.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public Pedido criar(Pedido pedido) {

        pedido.setData(LocalDateTime.now());
        pedido.setStatus(StatusPedido.CRIADO);

        double total = 0.0;

        for (ItemPedido item : pedido.getItens()) {

            Produto produto = produtoRepository.findById(
                    item.getProduto().getId()
            ).orElseThrow(() -> new RuntimeException("Produto não encontrado"));

            if (produto.getEstoque() < item.getQuantidade()) {
                throw new RuntimeException("Estoque insuficiente");
            }

            produto.setEstoque(
                    produto.getEstoque() - item.getQuantidade()
            );

            item.setPrecoUnitario(produto.getPreco());
            item.setPedido(pedido);

            total += item.getQuantidade() * item.getPrecoUnitario();
        }

        pedido.setTotal(total);

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido atualizarStatus(Long id, StatusPedido status) {

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

        if (pedido.getStatus() == StatusPedido.CRIADO &&
                status == StatusPedido.PAGO) {
            pedido.setStatus(status);
        }
        else if (pedido.getStatus() == StatusPedido.PAGO &&
                status == StatusPedido.ENVIADO) {
            pedido.setStatus(status);
        }
        else {
            throw new RuntimeException("Fluxo inválido");
        }

        return pedido;
    }

    @Transactional
    public void cancelar(Long id) {

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

        if (pedido.getStatus() != StatusPedido.CRIADO) {
            throw new RuntimeException("Só pode cancelar pedido CRIADO");
        }

        pedido.setStatus(StatusPedido.CANCELADO);
    }

    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    public Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    }
}