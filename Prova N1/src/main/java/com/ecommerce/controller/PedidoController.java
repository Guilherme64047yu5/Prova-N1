package com.ecommerce.controller;

import com.ecommerce.model.Pedido;
import com.ecommerce.model.StatusPedido;
import com.ecommerce.service.PedidoService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    public Pedido criar(@RequestBody Pedido pedido) {
        return service.criar(pedido);
    }

    @PatchMapping("/{id}/status")
    public Pedido status(@PathVariable Long id, @RequestBody StatusPedido status) {
        return service.atualizarStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public void cancelar(@PathVariable Long id){
        service.cancelar(id);
    }
}