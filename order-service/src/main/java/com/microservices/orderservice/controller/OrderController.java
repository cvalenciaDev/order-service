package com.microservices.orderservice.controller;

import com.microservices.orderservice.dto.request.CreateOrderRequest;
import com.microservices.orderservice.dto.request.UpdateOrderStatusRequest;
import com.microservices.orderservice.dto.response.OrderResponse;
import com.microservices.orderservice.entity.OrderStatus;
import com.microservices.orderservice.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * Crear un nuevo pedido
     * POST /orders
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("Solicitud para crear orden: {}", request);
        OrderResponse response = orderService.createOrder(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    /**
     * Obtener pedido por ID
     * GET /orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        log.info("Solicitud para obtener orden con ID: {}", id);
        OrderResponse response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtener todos los pedidos de un usuario
     * GET /orders/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByUserId(@PathVariable Long userId) {
        log.info("Solicitud para obtener órdenes del usuario: {}", userId);
        List<OrderResponse> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }
    
    /**
     * Obtener todas las órdenes (Admin)
     * GET /orders
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) OrderStatus status) {
        log.info("Solicitud para obtener todas las órdenes");
        
        if (status != null) {
            List<OrderResponse> orders = orderService.getOrdersByStatus(status);
            return ResponseEntity.ok(orders);
        }
        
        List<OrderResponse> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
    
    /**
     * Actualizar estado del pedido
     * PUT /orders/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        log.info("Solicitud para actualizar estado de orden {} a {}", id, request.getStatus());
        OrderResponse response = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Cancelar un pedido
     * DELETE /orders/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long id) {
        log.info("Solicitud para cancelar orden: {}", id);
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Health check endpoint
     * GET /orders/health
     */
    @GetMapping("/health")
    public String healthCheck() {
        return "Order Service is running";
    }
}
