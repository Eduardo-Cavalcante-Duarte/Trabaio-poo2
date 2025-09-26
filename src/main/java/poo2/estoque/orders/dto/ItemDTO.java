package poo2.estoque.orders.dto;

public record ItemDTO(
    Long id,
    String name,
    int quantity,
    double price) {
}
