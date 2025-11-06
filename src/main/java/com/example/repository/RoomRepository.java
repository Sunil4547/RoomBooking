package com.example.repository;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.example.model.Room;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class RoomRepository {

    private final DynamoDBMapper mapper;

    public RoomRepository(AmazonDynamoDB amazonDynamoDB) {
        this.mapper = new DynamoDBMapper(amazonDynamoDB);
    }

    public Optional<Room> findById(String roomId) {
        return Optional.ofNullable(mapper.load(Room.class, roomId))
                .filter(room -> !room.getDeleted());
    }

    public List<Room> findAll() {
        DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
        List<Room> rooms = mapper.scan(Room.class, scanExpression);
        return rooms.stream()
                .filter(room -> !room.getDeleted())
                .collect(Collectors.toList());
    }

    public void save(Room room) {
        mapper.save(room);
    }
}