package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.Crust;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrustRepository extends JpaRepository<Crust, Long> {
}