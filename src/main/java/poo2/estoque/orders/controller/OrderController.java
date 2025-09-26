package poo2.estoque.orders.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import poo2.estoque.orders.dto.OrderCreateDTO;
import poo2.estoque.orders.dto.OrderDTO;
import poo2.estoque.orders.service.OrderService;

@RestController
@RequestMapping("/orders")

public class OrderController {
  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @GetMapping
  public ResponseEntity<List<OrderDTO>> listAll() {
    List<OrderDTO> orders = orderService.listAll();
    return ResponseEntity.ok(orders);
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrderDTO> get(@PathVariable Long id) {
    OrderDTO order = orderService.get(id);
    return ResponseEntity.ok(order);
  }

  @PostMapping
  public ResponseEntity<OrderDTO> create(@RequestBody @Valid OrderCreateDTO dto) {
    OrderDTO createdOrder = orderService.create(dto);

    return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
  }

  @PutMapping("/{id}")
  public ResponseEntity<OrderDTO> update(@PathVariable Long id, @RequestBody @Valid OrderCreateDTO dto) {
    OrderDTO updatedOrder = orderService.update(id, dto);
    return ResponseEntity.ok(updatedOrder);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    orderService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
