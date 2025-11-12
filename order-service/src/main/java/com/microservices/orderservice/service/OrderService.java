package com.microservices.orderservice.service;

import com.microservices.orderservice.client.AuthServiceClient;
import com.microservices.orderservice.client.ProductServiceClient;
import com.microservices.orderservice.dto.external.ProductDTO;
import com.microservices.orderservice.dto.request.CreateOrderRequest;
import com.microservices.orderservice.dto.request.OrderItemRequest;
import com.microservices.orderservice.dto.request.UpdateOrderStatusRequest;
import com.microservices.orderservice.dto.response.OrderResponse;
import com.microservices.orderservice.entity.Order;
import com.microservices.orderservice.entity.OrderItem;
import com.microservices.orderservice.entity.OrderStatus;
import com.microservices.orderservice.exception.InvalidOrderException;
import com.microservices.orderservice.exception.ResourceNotFoundException;
import com.microservices.orderservice.mapper.OrderMapper;
import com.microservices.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    private final AuthServiceClient authServiceClient;
    private final OrderMapper orderMapper;

    // ============================================================
    //                     CREAR ORDEN
    // ============================================================
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creando nueva orden para usuario: {}", request.getUserId());

        // Validar que hay items en el pedido
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new InvalidOrderException("El pedido debe contener al menos un item");
        }

        // Validar que solo hay UN producto por pedido
        if (request.getItems().size() > 1) {
            throw new InvalidOrderException("Solo se puede comprar un producto a la vez");
        }

        // Crear la orden base
        Order order = Order.builder()
                .userId(request.getUserId())
                .date(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .notes(request.getNotes())
                .items(new ArrayList<>())
                .build();

        // Crear el catálogo de productos
        Map<Long, Map<String, Object>> productCatalog = createProductCatalog();

        // Procesar el único item del pedido
        OrderItemRequest itemRequest = request.getItems().get(0);
        Map<String, Object> product = productCatalog.get(itemRequest.getProductId());

        if (product == null) {
            throw new InvalidOrderException("Producto no encontrado con ID: " + itemRequest.getProductId());
        }

        // Validar cantidad mínima y máxima
        if (itemRequest.getQuantity() < 1) {
            throw new InvalidOrderException("La cantidad debe ser al menos 1");
        }
        if (itemRequest.getQuantity() > 10) {
            throw new InvalidOrderException("La cantidad máxima es 10 unidades por pedido");
        }

        // Crear item de la orden con datos del catálogo
        OrderItem orderItem = OrderItem.builder()
                .productId(itemRequest.getProductId())
                .quantity(itemRequest.getQuantity())
                .price(new BigDecimal(product.get("price").toString()))
                .productName((String) product.get("name"))
                .productSize(itemRequest.getSize() != null ? itemRequest.getSize() : "M")
                .productColour(itemRequest.getColour() != null ? itemRequest.getColour() : "N/A")
                .build();

        order.addItem(orderItem);

        // Calcular total
        order.calculateTotal();

        // Guardar en base de datos
        Order savedOrder = orderRepository.save(order);

        log.info("Orden creada exitosamente con ID: {} - Producto: {} - Cantidad: {} - Talla: {} - Color: {}",
                savedOrder.getId(),
                orderItem.getProductName(),
                orderItem.getQuantity(),
                orderItem.getProductSize(),
                orderItem.getProductColour());

        return orderMapper.toOrderResponse(savedOrder);
    }

    // ============================================================
    //                     OBTENER ORDEN POR ID
    // ============================================================
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        log.info("Obteniendo orden con ID: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));

        return orderMapper.toOrderResponse(order);
    }

    // ============================================================
    //                     ÓRDENES POR USUARIO
    // ============================================================
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        log.info("Obteniendo órdenes del usuario: {}", userId);

        List<Order> orders = orderRepository.findByUserIdOrderByDateDesc(userId);

        return orders.stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    //                     TODAS LAS ÓRDENES
    // ============================================================
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        log.info("Obteniendo todas las órdenes");

        List<Order> orders = orderRepository.findAll();

        return orders.stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    //                   ACTUALIZAR ESTADO DE ORDEN
    // ============================================================
    @Transactional
    public OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request) {
        log.info("Actualizando estado de orden {} a {}", id, request.getStatus());

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));

        // Validar transición de estado
        validateStatusTransition(order.getStatus(), request.getStatus());

        order.setStatus(request.getStatus());

        if (request.getNotes() != null && !request.getNotes().isEmpty()) {
            order.setNotes(order.getNotes() + "\n" + request.getNotes());
        }

        Order updatedOrder = orderRepository.save(order);

        log.info("Estado de orden actualizado exitosamente");

        return orderMapper.toOrderResponse(updatedOrder);
    }

    // ============================================================
    //                     CANCELAR ORDEN
    // ============================================================
    @Transactional
    public void cancelOrder(Long id) {
        log.info("Cancelando orden: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));

        if (order.getStatus() == OrderStatus.DELIVERED ||
                order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderException(
                    "No se puede cancelar una orden con estado: " + order.getStatus().getDisplayName());
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        log.info("Orden cancelada exitosamente");
    }

    // ============================================================
    //                ÓRDENES POR ESTADO
    // ============================================================
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        log.info("Obteniendo órdenes con estado: {}", status);

        List<Order> orders = orderRepository.findByStatus(status);

        return orders.stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    //             VALIDACIÓN DE TRANSICIÓN DE ESTADO
    // ============================================================
    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("No se puede cambiar el estado de una orden cancelada");
        }

        if (currentStatus == OrderStatus.DELIVERED && newStatus != OrderStatus.CANCELLED) {
            throw new InvalidOrderException("No se puede cambiar el estado de una orden entregada");
        }
    }

    // ============================================================
    //             CATÁLOGO DE PRODUCTOS LOCAL (mock)
    // ============================================================
    private Map<Long, Map<String, Object>> createProductCatalog() {
        Map<Long, Map<String, Object>> catalog = new HashMap<>();
        addProduct(catalog, 1L, "Camiseta Básica", 25.00);
        addProduct(catalog, 2L, "Jean", 45.00);
        addProduct(catalog, 3L, "Chaqueta de Cuero", 120.00);
        addProduct(catalog, 4L, "Zapatillas Deportivas", 80.00);
        addProduct(catalog, 5L, "Vestido", 55.00);
        addProduct(catalog, 6L, "Suéter de Lana", 65.00);
        addProduct(catalog, 7L, "Pantalón Deportivo", 35.00);
        addProduct(catalog, 8L, "Blusa", 40.00);
        return catalog;
    }

    private void addProduct(Map<Long, Map<String, Object>> catalog, Long id, String name, Double price) {
        Map<String, Object> product = new HashMap<>();
        product.put("name", name);
        product.put("price", price);
        catalog.put(id, product);
    }
}
