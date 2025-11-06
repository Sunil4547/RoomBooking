package com.example.service;

import com.example.model.Room;
import com.example.repository.RoomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
public class RoomService {

    private static final Logger logger = LoggerFactory.getLogger(RoomService.class);
    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    public List<Room> getAllRooms() {
        logger.info("Fetching all available rooms");
        return repository.findAll();
    }

    public Optional<Room> getRoomById(String roomId) {
        logger.info("Fetching room by ID: {}", roomId);
        return repository.findById(roomId);
    }

    public Room createRoom(Room room, String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }
        room.setRoomId(UUID.randomUUID().toString());
        room.setCreatedBy(userId);
        room.setCreatedAt(Instant.now().toString());
        repository.save(room);
        logger.info("Created room: {}", room);
        return room;
    }

    public Room updateRoom(String roomId, Room updatedRoom, String userId) {
        logger.info("Updating room: {}", roomId);
        Room existingRoom = repository.findById(roomId)
                .orElseThrow(() -> new NoSuchElementException("Room not found"));

        existingRoom.setRoomName(updatedRoom.getRoomName());
        existingRoom.setCapacity(updatedRoom.getCapacity());
        existingRoom.setAvailable(updatedRoom.isAvailable());
        repository.save(existingRoom);
        return existingRoom;
    }

    public void deleteRoom(String roomId, String userId) {
        logger.info("Soft deleting room: {}", roomId);
        Room room = repository.findById(roomId)
                .orElseThrow(() -> new NoSuchElementException("Room not found"));
        room.setDeleted(true);
        repository.save(room);
    }
}