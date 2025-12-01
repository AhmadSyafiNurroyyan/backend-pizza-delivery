package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.response.MenuResponse;
import com.kelompok1.pizzadelivery.entity.Pizza;
import com.kelompok1.pizzadelivery.repository.PizzaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuService {

  private final PizzaRepository pizzaRepository;

  public List<MenuResponse> getAllMenu() {
    List<Pizza> pizzas = pizzaRepository.findAll();

    return pizzas.stream()
        .map(pizza -> MenuResponse.builder()
            .idMenu(pizza.getIdMenu())
            .namaMenu(pizza.getNamaMenu())
            .deskripsi(pizza.getDeskripsi())
            .kategori(pizza.getKategori())
            .harga(pizza.getHarga())
            .stok(pizza.getStok())
            .status(pizza.getStatus())
            .gambar(pizza.getGambar())
            .build())
        .collect(Collectors.toList());
  }
}
