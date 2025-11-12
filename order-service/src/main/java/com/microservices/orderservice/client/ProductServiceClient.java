package com.microservices.orderservice.client;

import com.microservices.orderservice.dto.external.ProductDTO;
import com.microservices.orderservice.exception.ExternalServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@Slf4j
public class ProductServiceClient {
    
    private final WebClient webClient;
    
    public ProductServiceClient(@Value("${service.product.url}") String productServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(productServiceUrl)
                .build();
    }
    
    public ProductDTO getProductById(Long productId) {
        try {
            log.info("Consultando producto con ID: {}", productId);
            
            return webClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .bodyToMono(ProductDTO.class)
                    .timeout(Duration.ofSeconds(5))
                    .onErrorResume(error -> {
                        log.error("Error al obtener producto {}: {}", productId, error.getMessage());
                        return Mono.error(new ExternalServiceException(
                                "No se pudo obtener información del producto: " + productId));
                    })
                    .block();
                    
        } catch (Exception e) {
            log.error("Error en comunicación con Product Service: {}", e.getMessage());
            throw new ExternalServiceException("Error al comunicarse con el servicio de productos");
        }
    }
    
    public boolean checkProductAvailability(Long productId, Integer quantity) {
        try {
            log.info("Verificando disponibilidad del producto {} cantidad: {}", productId, quantity);
            
            // Aquí podrías llamar a un endpoint específico del Product Service
            // que verifique stock disponible
            ProductDTO product = getProductById(productId);
            
            // Por ahora solo verificamos que el producto existe
            return product != null;
            
        } catch (Exception e) {
            log.error("Error al verificar disponibilidad: {}", e.getMessage());
            return false;
        }
    }
}
