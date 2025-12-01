package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.Pizza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PizzaRepository extends JpaRepository<Pizza, Long> {
  List<Pizza> findByAvailableTrue();

  List<Pizza> findByCategory(String category);

  List<Pizza> findByCategoryAndAvailableTrue(String category);

  List<Pizza> findByNameContainingIgnoreCase(String name);
}
