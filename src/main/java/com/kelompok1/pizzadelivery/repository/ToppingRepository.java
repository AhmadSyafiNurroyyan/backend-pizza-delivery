package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.Topping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ToppingRepository extends JpaRepository<Topping, Long> {
  List<Topping> findByIdIn(List<Long> ids);
}