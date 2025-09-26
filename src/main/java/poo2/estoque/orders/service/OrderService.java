package poo2.estoque.orders.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import poo2.estoque.orders.dto.ItemCreateDTO;
import poo2.estoque.orders.dto.ItemDTO;
import poo2.estoque.orders.dto.OrderCreateDTO;
import poo2.estoque.orders.dto.OrderDTO;
import poo2.estoque.orders.entity.Item;
import poo2.estoque.orders.entity.Order;
import poo2.estoque.orders.repository.ItemRepository;
import poo2.estoque.orders.repository.OrderRepository;

@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final ItemRepository itemRepository;

  public OrderService(OrderRepository orderRepository, ItemRepository itemRepository) {
    this.orderRepository = orderRepository;
    this.itemRepository = itemRepository;
  }

  public List<OrderDTO> listAll() {
    return orderRepository.findAll().stream()
        .map(this::toDTO)
        .collect(Collectors.toList());
  }

  public OrderDTO get(Long id) {
    return orderRepository.findById(id)
        .map(this::toDTO)
        .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
  }

  @Transactional
  public OrderDTO create(OrderCreateDTO dto) {
    Order order = new Order();
    order.setCreatedAt(LocalDateTime.now());
    List<Item> items = dto.items().stream()
        .map(this::toEntity)
        .peek(i -> i.setOrder(order))
        .collect(Collectors.toList());
    order.setItems(items);
    Order savedOrder = orderRepository.save(order);
    itemRepository.saveAll(items);
    return toDTO(savedOrder);
  }

  @Transactional
  public OrderDTO update(Long id, OrderCreateDTO dto) {
    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));

    // Remove todos os itens antigos do banco
    List<Item> oldItems = new ArrayList<>(order.getItems());
    itemRepository.deleteAll(oldItems);
    
    // Cria novos itens
    List<Item> items = dto.items().stream()
        .map(this::toEntity)
        .peek(i -> i.setOrder(order))
        .collect(Collectors.toList());
    
    // Salva os novos itens
    List<Item> savedItems = itemRepository.saveAll(items);
    
    // Atualiza a lista no order
    order.setItems(savedItems);
    
    return toDTO(order);
  }

  @Transactional
  public void delete(Long id) {
    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    orderRepository.delete(order);
  }

  private OrderDTO toDTO(Order order) {
    List<ItemDTO> itemDTOs = order.getItems().stream()
        .map(i -> new ItemDTO(i.getId(), i.getName(), i.getQuantity(),
            i.getPrice()))
        .collect(Collectors.toList());
    double total = itemDTOs.stream().mapToDouble(i -> i.price() *
        i.quantity()).sum();
    return new OrderDTO(order.getId(), order.getCreatedAt(), itemDTOs,
        total);
  }

  private Item toEntity(ItemCreateDTO dto) {
    Item i = new Item();
    i.setName(dto.name());
    i.setQuantity(dto.quantity());
    i.setPrice(dto.price());
    return i;
  }
}
