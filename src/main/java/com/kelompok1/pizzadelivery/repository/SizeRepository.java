package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SizeRepository extends JpaRepository<Size, Long> {
}