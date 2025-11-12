package com.microservices.orderservice.client;

import com.microservices.orderservice.dto.external.UserDTO;
import com.microservices.orderservice.exception.ExternalServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@Slf4j
public class AuthServiceClient {
    
    private final WebClient webClient;
    
    public AuthServiceClient(@Value("${service.auth.url}") String authServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(authServiceUrl)
                .build();
    }
    
    public UserDTO getUserById(Long userId) {
        try {
            log.info("Consultando usuario con ID: {}", userId);
            
            return webClient.get()
                    .uri("/users/{id}", userId)
                    .retrieve()
                    .bodyToMono(UserDTO.class)
                    .timeout(Duration.ofSeconds(5))
                    .onErrorResume(error -> {
                        log.error("Error al obtener usuario {}: {}", userId, error.getMessage());
                        return Mono.error(new ExternalServiceException(
                                "No se pudo obtener información del usuario: " + userId));
                    })
                    .block();
                    
        } catch (Exception e) {
            log.error("Error en comunicación con Auth Service: {}", e.getMessage());
            throw new ExternalServiceException("Error al comunicarse con el servicio de autenticación");
        }
    }
    
    public boolean validateUser(Long userId) {
        try {
            UserDTO user = getUserById(userId);
            return user != null;
        } catch (Exception e) {
            log.error("Error al validar usuario: {}", e.getMessage());
            return false;
        }
    }
}
