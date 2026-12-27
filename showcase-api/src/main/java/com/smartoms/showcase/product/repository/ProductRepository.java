package com.smartoms.showcase.product.repository;

import com.smartoms.showcase.product.entity.ShowcaseProduct;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<ShowcaseProduct, Long> {
    boolean existsByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select product from ShowcaseProduct product where product.id = :id")
    Optional<ShowcaseProduct> findLockedById(@Param("id") Long id);
}
