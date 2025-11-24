package com.hackerrank.sample.repository;

import com.hackerrank.sample.model.Category;
import com.hackerrank.sample.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

}
