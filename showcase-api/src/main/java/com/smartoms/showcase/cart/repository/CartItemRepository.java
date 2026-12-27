package com.smartoms.showcase.cart.repository;

import com.smartoms.showcase.cart.entity.DemoCartItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<DemoCartItem, Long> {
    List<DemoCartItem> findByCartIdOrderByIdAsc(String cartId);
    Optional<DemoCartItem> findByCartIdAndProductId(String cartId, Long productId);
    void deleteByCartIdAndProductId(String cartId, Long productId);
    void deleteByCartId(String cartId);
}
