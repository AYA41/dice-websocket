package com.example.aya.dice_roller_websocket.controller;

import com.example.aya.dice_roller_websocket.service.RoomService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RoomPageController {

    private final RoomService service;

    public RoomPageController(RoomService service) {
        this.service = service;
    }

    @GetMapping("/create-room")
    public String createRoom(@RequestParam String name) {
        String roomId = service.createRoom();
        return "redirect:/room?room=" + roomId + "&name=" + name;
    }


    @GetMapping("/room")
    public String room() {
        return "room";
    }
}
