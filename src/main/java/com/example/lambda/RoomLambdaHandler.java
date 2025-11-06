package com.example.lambda;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.lambda.runtime.Context;
import com.example.config.DynamoDBConfig;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.example.model.Room;
import com.example.service.RoomService;
import org.springframework.context.annotation.Bean;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class RoomLambdaHandler implements RequestHandler<Map<String, Object>, ApiGatewayResponse> {

    private final DynamoDBMapper dynamoDBMapper;

    public RoomLambdaHandler() {
        this.dynamoDBMapper = new DynamoDBMapper(DynamoDBConfig.getClient());
    }

    @Override
    public ApiGatewayResponse handleRequest(Map<String, Object> input, Context context) {
        context.getLogger().log("Received request: " + input + "\n");

        Map<String, String> headers = (Map<String, String>) input.get("headers");
        String roomId = headers != null ? headers.get("roomId") : null;
        String userId = headers != null ? headers.get("userId") : null;

        // Validate mandatory userId
        if (userId == null || userId.trim().isEmpty()) {
            return ApiGatewayResponse.builder()
                    .setStatusCode(400)
                    .setObjectBody(Collections.singletonMap("error", "userId is mandatory"))
                    .build();
        }

        String httpMethod = Optional.ofNullable((String) input.get("httpMethod")).orElse("GET");

        switch (httpMethod.toUpperCase()) {
            case "GET":
                return handleGet(roomId, context);
            case "POST":
                return handleCreate(input, context, userId);
            case "PUT":
                return handleUpdate(input, context);
            case "DELETE":
                return handleDelete(roomId, context);
            default:
                return ApiGatewayResponse.builder()
                        .setStatusCode(405)
                        .setObjectBody(Collections.singletonMap("error", "Method not allowed"))
                        .build();
        }
    }

    private ApiGatewayResponse handleGet(String roomId, Context context) {
        if (roomId != null) { // Get single room
            Room room = dynamoDBMapper.load(Room.class, roomId);
            if (room == null || Boolean.TRUE.equals(room.isDeleted())) {
                return ApiGatewayResponse.builder()
                        .setStatusCode(404)
                        .setObjectBody(Collections.singletonMap("error", "Room not found"))
                        .build();
            }
            context.getLogger().log("Room retrieved: " + room + "\n");
            return ApiGatewayResponse.builder()
                    .setStatusCode(200)
                    .setObjectBody(room)
                    .build();
        } else { // Get all rooms
            List<Room> rooms = dynamoDBMapper.scan(Room.class, null)
                    .stream()
                    .filter(r -> !Boolean.TRUE.equals(r.isDeleted()))
                    .collect(Collectors.toList());

            context.getLogger().log("All active rooms retrieved: " + rooms.size() + "\n");
            return ApiGatewayResponse.builder()
                    .setStatusCode(200)
                    .setObjectBody(rooms)
                    .build();
        }
    }

    private ApiGatewayResponse handleCreate(Map<String, Object> input, Context context, String userId) {
        Map<String, Object> body = (Map<String, Object>) input.get("body");

        String roomName = (String) body.get("roomName");
        String location = (String) body.get("location");
        Integer capacity = (Integer) body.get("capacity");

        if (roomName == null || location == null || capacity == null) {
            return ApiGatewayResponse.builder()
                    .setStatusCode(400)
                    .setObjectBody(Collections.singletonMap("error", "roomName, location and capacity are mandatory"))
                    .build();
        }

        Room room = new Room();
        room.setRoomId(UUID.randomUUID().toString());
        room.setRoomName(roomName);
        room.setLocation(location);
        room.setCapacity(capacity);
        room.setDeleted(false);
        room.setAvailable(true);
        room.setCreatedBy(userId);
        room.setCreatedAt(Instant.now().toString());

        dynamoDBMapper.save(room);
        context.getLogger().log("Room created: " + room + "\n");

        return ApiGatewayResponse.builder()
                .setStatusCode(201)
                .setObjectBody(room)
                .build();
    }

    private ApiGatewayResponse handleUpdate(Map<String, Object> input, Context context) {
        Map<String, Object> body = (Map<String, Object>) input.get("body");
        Map<String, String> headers = (Map<String, String>) input.get("headers");
        String roomId = headers != null ? headers.get("roomId") : null;

        if (roomId == null || roomId.trim().isEmpty()) {
            return ApiGatewayResponse.builder()
                    .setStatusCode(400)
                    .setObjectBody(Collections.singletonMap("error", "Room ID is mandatory for update"))
                    .build();
        }

        Room room = dynamoDBMapper.load(Room.class, roomId);
        if (room == null || Boolean.TRUE.equals(room.isDeleted())) {
            return ApiGatewayResponse.builder()
                    .setStatusCode(404)
                    .setObjectBody(Collections.singletonMap("error", "Room not found"))
                    .build();
        }

        Optional.ofNullable((String) body.get("roomName")).ifPresent(room::setRoomName);
        Optional.ofNullable((String) body.get("location")).ifPresent(room::setLocation);
        Optional.ofNullable((Integer) body.get("capacity")).ifPresent(room::setCapacity);
        Optional.ofNullable((Boolean) body.get("available")).ifPresent(room::setAvailable);

        dynamoDBMapper.save(room);
        context.getLogger().log("Room updated: " + room + "\n");

        return ApiGatewayResponse.builder()
                .setStatusCode(200)
                .setObjectBody(room)
                .build();
    }

    private ApiGatewayResponse handleDelete(String roomId, Context context) {
        if (roomId == null || roomId.trim().isEmpty()) {
            return ApiGatewayResponse.builder()
                    .setStatusCode(400)
                    .setObjectBody(Collections.singletonMap("error", "Room ID is mandatory for delete"))
                    .build();
        }

        Room room = dynamoDBMapper.load(Room.class, roomId);
        if (room == null || Boolean.TRUE.equals(room.isDeleted())) {
            return ApiGatewayResponse.builder()
                    .setStatusCode(404)
                    .setObjectBody(Collections.singletonMap("error", "Room not found"))
                    .build();
        }

        room.setDeleted(true);
        dynamoDBMapper.save(room);
        context.getLogger().log("Room soft-deleted: " + room + "\n");

        return ApiGatewayResponse.builder()
                .setStatusCode(200)
                .setObjectBody(Collections.singletonMap("message", "Room deleted successfully"))
                .build();
    }
}