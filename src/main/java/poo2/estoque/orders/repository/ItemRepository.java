package poo2.estoque.orders.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;
import poo2.estoque.orders.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    @Modifying
    @Transactional
    @Query("DELETE FROM Item i WHERE i.order.id = :orderId")
    void deleteByOrderId(@Param("orderId") Long orderId);
}
