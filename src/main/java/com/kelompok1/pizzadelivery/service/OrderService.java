package com.kelompok1.pizzadelivery.service;

import com.kelompok1.pizzadelivery.dto.request.OrderRequest;
import com.kelompok1.pizzadelivery.dto.request.PaymentRequest;
import com.kelompok1.pizzadelivery.dto.response.OrderHistoryResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderItemResponse;
import com.kelompok1.pizzadelivery.dto.response.OrderResponse;
import com.kelompok1.pizzadelivery.entity.*;
import com.kelompok1.pizzadelivery.enums.OrderStatus;
import com.kelompok1.pizzadelivery.repository.*;
import com.kelompok1.pizzadelivery.enums.PaymentMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

  private final OrderRepository orderRepository;
  private final UserRepository userRepository;
  private final OutletRepository outletRepository;
  private final PizzaRepository pizzaRepository;
  private final SizeRepository sizeRepository;
  private final CrustRepository crustRepository;
  private final ToppingRepository toppingRepository;
  private final OrderItemRepository orderItemRepository;
  private final ReviewRepository reviewRepository;

  /**
   * Generate unique order number format: ORD-YYYYMMDD-XXXXX
   * Example: ORD-20231210-12345
   */
  private String generateOrderNumber() {
    String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    String randomPart = String.format("%05d", new Random().nextInt(100000));
    String orderNumber = "ORD-" + datePart + "-" + randomPart;

    // Check if order number exists, regenerate if duplicate
    while (orderRepository.existsByOrderNumber(orderNumber)) {
      randomPart = String.format("%05d", new Random().nextInt(100000));
      orderNumber = "ORD-" + datePart + "-" + randomPart;
    }

    return orderNumber;
  }

  @Transactional
  public OrderResponse createOrder(OrderRequest request, String userEmail) {
    System.out.println("🛒 [CREATE ORDER] Starting order creation for user: " + userEmail);
    System.out.println("📍 [CREATE ORDER] Outlet ID: " + request.getIdOutlet());
    System.out
        .println("🍕 [CREATE ORDER] Items count: " + (request.getItems() != null ? request.getItems().size() : 0));

    // Get user
    User user = userRepository.findByEmail(userEmail)
        .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

    System.out.println("👤 [CREATE ORDER] User found: " + user.getNama() + " (ID: " + user.getIdAkun() + ")");

    // Get outlet
    Outlet outlet = outletRepository.findById(request.getIdOutlet())
        .orElseThrow(() -> new RuntimeException("Outlet tidak ditemukan"));

    System.out.println("🏪 [CREATE ORDER] Outlet found: " + outlet.getNama() + " (ID: " + outlet.getIdOutlet() + ")");

    // Create order
    Order order = new Order();
    order.setOrderNumber(generateOrderNumber()); // Generate unique order number
    order.setUser(user);
    order.setOutlet(outlet);
    order.setCustomerName(user.getNama()); // Denormalized for staff frontend
    order.setAlamatKirim(request.getAlamatKirim());
    order.setCatatan(request.getCatatan());
    order.setStatusPesanan(OrderStatus.PENDING);
    order.setTanggalPesan(LocalDateTime.now());

    // Set payment method if provided
    if (request.getMetodeBayar() != null && !request.getMetodeBayar().isEmpty()) {
      try {
        order.setMetodeBayar(PaymentMethod.valueOf(request.getMetodeBayar()));
      } catch (IllegalArgumentException e) {
        throw new RuntimeException("Metode bayar tidak valid: " + request.getMetodeBayar());
      }
    }

    // Calculate total and create order items
    double totalHarga = 0.0;
    List<OrderItem> orderItems = new ArrayList<>();

    for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
      // Get pizza
      Pizza pizza = pizzaRepository.findById(itemReq.getPizzaId())
          .orElseThrow(() -> new RuntimeException("Pizza tidak ditemukan"));

      // Get size
      Size size = sizeRepository.findById(itemReq.getSizeId())
          .orElseThrow(() -> new RuntimeException("Size tidak ditemukan"));

      // Get crust
      Crust crust = crustRepository.findById(itemReq.getCrustId())
          .orElseThrow(() -> new RuntimeException("Crust tidak ditemukan"));

      // Calculate item price
      double basePrice = pizza.getHarga() * size.getPriceMultiplier();
      double itemPrice = basePrice + crust.getAdditionalPrice();

      // Add toppings price
      double toppingsPrice = 0.0;
      if (itemReq.getToppingIds() != null && !itemReq.getToppingIds().isEmpty()) {
        List<Topping> toppings = toppingRepository.findByIdIn(itemReq.getToppingIds());
        toppingsPrice = toppings.stream()
            .mapToDouble(Topping::getPrice)
            .sum();
      }

      double pricePerItem = itemPrice + toppingsPrice;
      double subtotal = pricePerItem * itemReq.getQuantity();
      totalHarga += subtotal;

      // Create order item (will be saved after order is saved)
      OrderItem orderItem = new OrderItem();
      orderItem.setOrder(order);
      orderItem.setPizza(pizza);
      orderItem.setMenuName(pizza.getNamaMenu()); // Denormalized
      orderItem.setSize(size);
      orderItem.setSizeName(size.getName()); // Denormalized
      orderItem.setCrust(crust);
      orderItem.setCrustName(crust.getName()); // Denormalized
      orderItem.setQuantity(itemReq.getQuantity());
      orderItem.setPricePerItem(pricePerItem);
      orderItem.setSubtotal(subtotal);
      orderItem.setSpecialInstructions(itemReq.getSpecialInstructions());
      orderItem.setImageUrl(pizza.getGambar()); // Denormalized

      orderItems.add(orderItem);
    }

    order.setTotalHarga(totalHarga);

    // Save order first
    Order savedOrder = orderRepository.save(order);

    System.out.println("✅ [CREATE ORDER] Order saved with ID: " + savedOrder.getIdPesanan());
    System.out.println("📝 [CREATE ORDER] Order Number: " + savedOrder.getOrderNumber());
    System.out.println("👤 [CREATE ORDER] Customer Name (denormalized): " + savedOrder.getCustomerName());
    System.out.println("💰 [CREATE ORDER] Total: Rp " + savedOrder.getTotalHarga());

    // Save order items
    orderItemRepository.saveAll(orderItems);

    System.out.println("📦 [CREATE ORDER] Saved " + orderItems.size() + " order items");

    return OrderResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .idAkun(user.getIdAkun())
        .tanggalPesan(savedOrder.getTanggalPesan())
        .alamatKirim(savedOrder.getAlamatKirim())
        .totalHarga(savedOrder.getTotalHarga())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .metodeBayar(savedOrder.getMetodeBayar() != null ? savedOrder.getMetodeBayar().name() : null)
        .idOutlet(outlet.getIdOutlet())
        .catatan(savedOrder.getCatatan())
        .build();
  }

  @Transactional
  public OrderResponse processPayment(Long orderId, PaymentRequest request) {
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    if (order.getStatusPesanan() != OrderStatus.PENDING) {
      throw new RuntimeException("Pesanan sudah dibayar atau tidak valid");
    }

    order.setMetodeBayar(PaymentMethod.valueOf(request.getMetodeBayar()));
    // Payment success, keep status as PENDING waiting for staff to process
    Order savedOrder = orderRepository.save(order);

    return OrderResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .idAkun(savedOrder.getUser().getIdAkun())
        .tanggalPesan(savedOrder.getTanggalPesan())
        .alamatKirim(savedOrder.getAlamatKirim())
        .totalHarga(savedOrder.getTotalHarga())
        .metodeBayar(savedOrder.getMetodeBayar() != null ? savedOrder.getMetodeBayar().name() : null)
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .idOutlet(savedOrder.getOutlet().getIdOutlet())
        .catatan(savedOrder.getCatatan())
        .build();
  }

  @Transactional(readOnly = true)
  public List<OrderHistoryResponse> getOrderHistory(String userEmail) {
    User user = userRepository.findByEmail(userEmail)
        .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

    System.out
        .println("📜 [ORDER HISTORY] Fetching orders for user: " + user.getNama() + " (ID: " + user.getIdAkun() + ")");

    // Use JOIN FETCH query to eager load orderItems collection
    List<Order> orders = orderRepository.findByUserIdWithItems(user.getIdAkun());

    System.out.println("📜 [ORDER HISTORY] Found " + orders.size() + " orders");

    return orders.stream()
        .map(order -> {
          // Map order items to response
          List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
              .map(item -> OrderItemResponse.builder()
                  .id(item.getId())
                  .menuName(item.getMenuName())
                  .sizeName(item.getSizeName())
                  .crustType(item.getCrustName())
                  .quantity(item.getQuantity())
                  .price(item.getSubtotal())
                  .imageUrl(item.getImageUrl())
                  .specialNotes(item.getSpecialInstructions())
                  .build())
              .collect(Collectors.toList());

          System.out.println("📦 [ORDER HISTORY] Order #" + order.getIdPesanan() + " - " + order.getOrderNumber() + " ("
              + itemResponses.size() + " items)");

          // Check if order has a review
          OrderHistoryResponse.ReviewData reviewData = null;
          Review review = reviewRepository.findByOrder_IdPesanan(order.getIdPesanan()).orElse(null);
          if (review != null) {
            reviewData = OrderHistoryResponse.ReviewData.builder()
                .idUlasan(review.getIdUlasan())
                .rating(review.getRating())
                .komentar(review.getKomentar())
                .tanggalUlasan(review.getTanggalUlasan())
                .build();
            System.out.println(
                "⭐ [ORDER HISTORY] Order #" + order.getIdPesanan() + " has review: " + review.getRating() + " stars");
          }

          return OrderHistoryResponse.builder()
              .idRiwayatPemesanan(order.getIdPesanan()) // Using order ID as history ID
              .idPesanan(order.getIdPesanan())
              .orderNumber(order.getOrderNumber())
              .customerName(order.getCustomerName() != null ? order.getCustomerName() : user.getNama())
              .tanggalPemesanan(order.getTanggalPesan())
              .totalHarga(order.getTotalHarga())
              .statusPesanan(order.getStatusPesanan().name())
              .opsiUlasan(order.getOpsiUlasan() != null ? order.getOpsiUlasan() : false)
              .items(itemResponses)
              .ulasan(reviewData)
              .build();
        })
        .collect(Collectors.toList());
  }

  @Transactional
  public OrderResponse cancelOrder(Long orderId, String userEmail, String reason) {
    // Find order
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));

    // Verify ownership
    if (!order.getUser().getEmail().equals(userEmail)) {
      throw new RuntimeException("Anda tidak memiliki akses ke pesanan ini");
    }

    // Check if order can be cancelled (only PENDING and DIPROSES allowed)
    // User can only cancel before SIAP_DIANTAR (when staff marks as ready)
    if (order.getStatusPesanan() == OrderStatus.SIAP_DIANTAR) {
      throw new IllegalStateException("Pesanan tidak dapat dibatalkan karena sudah siap saji");
    }
    if (order.getStatusPesanan() == OrderStatus.DIKIRIM) {
      throw new IllegalStateException("Pesanan tidak dapat dibatalkan karena sudah diserahkan ke driver");
    }
    if (order.getStatusPesanan() == OrderStatus.DALAM_PERJALANAN) {
      throw new IllegalStateException("Pesanan tidak dapat dibatalkan karena sedang dalam perjalanan");
    }
    if (order.getStatusPesanan() == OrderStatus.SELESAI) {
      throw new IllegalStateException("Pesanan tidak dapat dibatalkan karena sudah selesai");
    }
    if (order.getStatusPesanan() == OrderStatus.DIBATALKAN) {
      throw new IllegalStateException("Pesanan sudah dibatalkan sebelumnya");
    }

    // Update order status to DIBATALKAN
    order.setStatusPesanan(OrderStatus.DIBATALKAN);
    if (reason != null && !reason.isEmpty()) {
      order.setCatatan(order.getCatatan() + "\n[ALASAN BATAL: " + reason + "]");
    }
    Order savedOrder = orderRepository.save(order);

    System.out.println("❌ [CANCEL ORDER] Order #" + orderId + " cancelled by user. Reason: " + reason);

    return OrderResponse.builder()
        .idPesanan(savedOrder.getIdPesanan())
        .orderNumber(savedOrder.getOrderNumber())
        .statusPesanan(savedOrder.getStatusPesanan().name())
        .tanggalPesan(savedOrder.getTanggalPesan())
        .totalHarga(savedOrder.getTotalHarga())
        .build();
  }
}
