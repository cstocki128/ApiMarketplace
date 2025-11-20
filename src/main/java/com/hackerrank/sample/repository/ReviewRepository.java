package com.hackerrank.sample.repository;

import com.hackerrank.sample.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByItemId(Long itemId);

    List<Review> findByReviewerId(Long reviewerId);

}
