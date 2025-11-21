package com.hackerrank.sample.repository;

import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.model.ItemStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    Optional<Item> findByStatus(ItemStatus status);

    List<Item> findBySellerId(Long sellerId);

    // Rango de precios (min/max)
    List<Item> findByPriceBetween(BigDecimal min, BigDecimal max);

    // Items cuyo precio sea mayor o igual a X
    List<Item> findByPriceGreaterThanEqual(BigDecimal price);

    // Items cuyo precio sea menor o igual a X
    List<Item> findByPriceLessThanEqual(BigDecimal price);

    List<Item> findByCategoryId(Long categoryId);

    @Query("SELECT i FROM Item i WHERE i.shipping.freeShipping = true " +
            "AND i.status = :status")
    List<Item> findItemsWithFreeShipping(@Param("status") ItemStatus status);

    // Top N items más caros
    @Query("SELECT i FROM Item i ORDER BY i.price DESC")
    List<Item> findTopMostExpensive();

    // Items recientes
    @Query("SELECT i FROM Item i ORDER BY i.createdAt DESC")
    List<Item> findMostRecent();
}
