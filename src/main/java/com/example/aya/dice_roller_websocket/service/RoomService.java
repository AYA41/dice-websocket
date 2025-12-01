package com.example.aya.dice_roller_websocket.service;

import com.example.aya.dice_roller_websocket.model.Room;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoomService {

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    public String createRoom() {
        String id = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        rooms.put(id, new Room(id));
        return id;
    }

    public Room getRoom(String id) {
        return rooms.get(id);
    }
}
