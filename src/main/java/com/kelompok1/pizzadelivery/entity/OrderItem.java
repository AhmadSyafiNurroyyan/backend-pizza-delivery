package com.kelompok1.pizzadelivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private Order order;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "pizza_id", nullable = false)
  private Pizza pizza;

  @Column(name = "menu_name")
  private String menuName; // Denormalized for staff frontend

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "size_id", nullable = false)
  private Size size;

  @Column(name = "size_name", length = 50)
  private String sizeName; // Denormalized

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "crust_id", nullable = false)
  private Crust crust;

  @Column(name = "crust_name", length = 50)
  private String crustName; // Denormalized

  @ManyToMany
  @JoinTable(name = "order_item_toppings", joinColumns = @JoinColumn(name = "order_item_id"), inverseJoinColumns = @JoinColumn(name = "topping_id"))
  private List<Topping> toppings = new ArrayList<>();

  @Column(nullable = false)
  private Integer quantity;

  @Column(nullable = false)
  private Double pricePerItem;

  @Column(nullable = false)
  private Double subtotal;

  @Column(name = "image_url", length = 500)
  private String imageUrl; // For staff frontend display

  private String specialInstructions; // Catatan khusus untuk item ini

  // Alias untuk compatibility
  public void setPrice(Double price) {
    this.pricePerItem = price;
  }

  public Double getPrice() {
    return this.pricePerItem;
  }
}
