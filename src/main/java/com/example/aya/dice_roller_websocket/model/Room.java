package com.example.aya.dice_roller_websocket.model;

import org.springframework.web.socket.WebSocketSession;

import java.util.*;

public class Room {

    private final String id;
    private final Map<String, WebSocketSession> players = new HashMap<>();
    private final List<String> history = new ArrayList<>();

    public Room(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public Map<String, WebSocketSession> getPlayers() { return players; }
    public List<String> getHistory() { return history; }

    public void addPlayer(String nickname, WebSocketSession session) {
        players.put(nickname, session);
    }

    public void addHistory(String record) {
        history.add(record);
    }
}
