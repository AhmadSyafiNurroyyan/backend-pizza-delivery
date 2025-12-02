package com.kelompok1.pizzadelivery.repository;

import com.kelompok1.pizzadelivery.entity.Pizza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PizzaRepository extends JpaRepository<Pizza, Long> {
  List<Pizza> findByStatus(String status);

  List<Pizza> findByKategori(String kategori);

  List<Pizza> findByKategoriAndStatus(String kategori, String status);

  List<Pizza> findByNamaMenuContainingIgnoreCase(String namaMenu);
}
