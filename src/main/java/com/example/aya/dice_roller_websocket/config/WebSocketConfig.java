package com.example.aya.dice_roller_websocket.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

/**
 * Конфигурация WebSocket для Spring Boot
 */
@Configuration                  // Этот класс является конфигурационным классом Spring
@EnableWebSocket                 // Включаем поддержку WebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final GameSocketHandler handler; // Наш кастомный обработчик сообщений WebSocket

    // Внедрение зависимостей через конструктор
    public WebSocketConfig(GameSocketHandler handler) {
        this.handler = handler;
    }

    /**
     * Метод для регистрации WebSocket эндпоинтов
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws")   // Регистрируем наш обработчик на пути /ws
                .setAllowedOrigins("*");      // Разрешаем соединения с любого источника (для разработки)
    }
}
