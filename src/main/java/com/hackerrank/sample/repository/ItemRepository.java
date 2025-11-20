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
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, String> {

    Optional<Item> findByIdAndStatus(Long id, ItemStatus status);

    List<Item> findBySellerId(Long sellerId);

    List<Item> findByCategoryId(Long categoryId);

    @Query("SELECT i FROM Item i WHERE i.status = :status ")
    List<Item> findTopSellingItems(@Param("status") ItemStatus status);

    @Query("SELECT i FROM Item i WHERE i.shipping.freeShipping = true " +
            "AND i.status = :status")
    List<Item> findItemsWithFreeShipping(@Param("status") ItemStatus status);
}
