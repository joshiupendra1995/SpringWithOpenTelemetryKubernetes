package com.spring.otel.controller;

import com.spring.otel.dto.Room;
import com.spring.otel.service.RoomService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
class RoomController {
    private static final Logger log = LoggerFactory.getLogger(RoomController.class);
    private final ObservationRegistry observations;
    private final RoomService roomService;


    @GetMapping("/v1/room")
    public List<Room> greeting() {
        return Observation.createNotStarted("room.show", observations).observe(() -> {
            log.info("Returning available rooms");
            return roomService.getAvailableRooms();
        });
    }
}
