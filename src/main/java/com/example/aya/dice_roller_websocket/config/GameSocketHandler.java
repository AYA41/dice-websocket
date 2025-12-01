package com.example.aya.dice_roller_websocket.config;

import com.example.aya.dice_roller_websocket.model.Room;
import com.example.aya.dice_roller_websocket.service.RoomService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Аннотация @Component делает этот класс Spring-компонентом, его Spring будет автоматически создавать и использовать
@Component
public class GameSocketHandler extends TextWebSocketHandler {

    // Сервис для работы с комнатами
    private final RoomService roomService;

    // ObjectMapper нужен для сериализации/десериализации JSON
    private final ObjectMapper mapper = new ObjectMapper();

    // Конструктор с внедрением RoomService через Spring
    public GameSocketHandler(RoomService roomService) {
        this.roomService = roomService;
    }

    // Основной метод, который вызывается, когда приходит текстовое сообщение по WebSocket
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

        // Преобразуем JSON сообщение в Map
        Map<String, Object> msg = mapper.readValue(message.getPayload(), Map.class);

        // Определяем тип сообщения: join (войти в комнату) или roll (бросок кубиков)
        String type = (String) msg.get("type");

        // Вызываем соответствующий обработчик
        switch (type) {
            case "join" -> handleJoin(session, msg);  // игрок входит в комнату
            case "roll" -> handleRoll(session, msg);  // игрок бросает кубики
        }
    }

    /**
     * Метод обработки входа в комнату
     */
    private void handleJoin(WebSocketSession session, Map<String, Object> msg) throws Exception {

        String roomId = (String) msg.get("room");    // получаем ID комнаты из сообщения
        String nickname = (String) msg.get("name");  // ник игрока

        // Если ID комнаты не передан — отправляем ошибку
        if (roomId == null || roomId.isBlank()) {
            session.sendMessage(new TextMessage(
                    mapper.writeValueAsString(Map.of(
                            "type", "error",
                            "message", "Room ID is missing"
                    ))
            ));
            return;
        }

        // Получаем объект комнаты из сервиса
        Room room = roomService.getRoom(roomId);
        if (room == null) { // если комнаты нет — отправляем ошибку
            session.sendMessage(new TextMessage(
                    mapper.writeValueAsString(Map.of(
                            "type", "error",
                            "message", "Room \"" + roomId + "\" does not exist"
                    ))
            ));
            return;
        }

        // Добавляем игрока в комнату
        room.addPlayer(nickname, session);

        // Добавляем запись в историю комнаты
        room.addHistory("Игрок " + nickname + " вошёл в комнату");

        // Отправляем текущую историю игроку, который только присоединился
        session.sendMessage(new TextMessage(
                mapper.writeValueAsString(Map.of(
                        "type", "history",
                        "history", room.getHistory()
                ))
        ));

        // Всем остальным игрокам комнаты отправляем системное сообщение о подключении нового игрока
        broadcast(room, Map.of(
                "type", "system",
                "message", nickname + " подключился"
        ));
    }

    /**
     * Метод обработки броска кубиков
     */
    private void handleRoll(WebSocketSession session, Map<String, Object> msg) throws Exception {
        String roomId = (String) msg.get("room");   // ID комнаты
        String name = (String) msg.get("name");     // ник игрока
        int dice = (int) msg.get("dice");           // тип кубика (4, 6, 10, 20, 100)
        int count = (int) msg.get("count");         // количество кубиков

        Room room = roomService.getRoom(roomId);
        if (room == null) return; // если комнаты нет — выходим

        // Генерируем случайные значения для броска кубиков
        List<Integer> results = new ArrayList<>();
        Random rnd = new Random();
        for (int i = 0; i < count; i++) {
            results.add(rnd.nextInt(dice) + 1); // rnd.nextInt(dice) от 0 до dice-1, +1 для правильного диапазона
        }

        // Формируем текстовое сообщение для истории
        String text = name + " бросил: " + results + " (сумма=" + results.stream().mapToInt(Integer::intValue).sum() + ")";
        room.addHistory(text); // добавляем в историю комнаты

        // Отправляем всем игрокам сообщение о броске
        broadcast(room, Map.of(
                "type", "roll",
                "text", text
        ));
    }

    /**
     * Метод для рассылки сообщения всем игрокам в комнате
     */
    private void broadcast(Room room, Object obj) throws Exception {
        // Преобразуем объект в JSON
        String payload = mapper.writeValueAsString(obj);

        // Отправляем каждому игроку в комнате
        for (WebSocketSession s : room.getPlayers().values()) {
            if (s.isOpen()) { // проверяем, что соединение открыто
                s.sendMessage(new TextMessage(payload));
            }
        }
    }
}
