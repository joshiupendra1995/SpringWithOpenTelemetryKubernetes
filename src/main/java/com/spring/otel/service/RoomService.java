package com.spring.otel.service;

import com.spring.otel.dto.Room;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {
    public List<Room> getAvailableRooms() {
        return List.of(
            new Room("Conference Room", "Meeting", 10),
            new Room("Board Room", "Meeting", 20),
            new Room("Meeting Room", "Meeting", 15)
        );
    }
    }
