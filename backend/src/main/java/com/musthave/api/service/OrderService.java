package com.musthave.api.service;

import com.musthave.api.dto.OrderRequest;
import com.musthave.api.dto.OrderResponse;
import com.musthave.api.entity.Clothing;
import com.musthave.api.entity.Order;
import com.musthave.api.repository.ClothingRepository;
import com.musthave.api.repository.OrderRepository;
import com.musthave.api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    private static final Duration SHIPPING_TIME = Duration.ofMinutes(5);

    private final OrderRepository orderRepository;
    private final ClothingRepository clothingRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, ClothingRepository clothingRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.clothingRepository = clothingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrderResponse create(Long userId, OrderRequest request) {
        Order order = new Order(userRepository.getReferenceById(userId));
        addItems(order, request);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list(Long userId) {
        return orderRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long userId, Long orderId) {
        return OrderResponse.from(find(userId, orderId));
    }

    @Transactional
    public OrderResponse update(Long userId, Long orderId, OrderRequest request) {
        Order order = find(userId, orderId);
        ensureNotShipped(order, "alterado");
        order.clearItems();
        addItems(order, request);
        return OrderResponse.from(order);
    }

    @Transactional
    public void delete(Long userId, Long orderId) {
        Order order = find(userId, orderId);
        ensureNotShipped(order, "cancelado");
        orderRepository.delete(order);
    }

    // O status é fictício e calculado pelo tempo no app; a regra fica aqui porque a API pode ser chamada direto.
    private void ensureNotShipped(Order order, String action) {
        LocalDateTime shippedAt = order.getCreatedAt().plus(SHIPPING_TIME);
        if (LocalDateTime.now().isAfter(shippedAt)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esse pedido já foi enviado e não pode ser " + action);
        }
    }

    // filtra pelo dono: pedido de outro usuário responde 404
    private Order find(Long userId, Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));
    }

    private void addItems(Order order, OrderRequest request) {
        for (OrderRequest.Item item : request.items()) {
            Clothing clothing = clothingRepository.findById(item.clothingId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Roupa " + item.clothingId() + " não existe"));
            order.addItem(clothing, item.quantity());
        }
    }
}
