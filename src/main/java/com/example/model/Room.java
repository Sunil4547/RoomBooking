package com.example.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = "Rooms")
public class Room {

    @DynamoDBHashKey(attributeName = "RoomId")
    private String roomId;

    @DynamoDBAttribute(attributeName = "RoomName")
    private String roomName;

    @DynamoDBAttribute(attributeName = "Location")
    private String location;

    @DynamoDBAttribute(attributeName = "Capacity")
    private int capacity;

    @DynamoDBAttribute(attributeName = "Deleted")
    private boolean deleted; // Soft delete flag

    @DynamoDBAttribute(attributeName = "CreatedBy")
    private String createdBy; // User ID of creator

    @DynamoDBAttribute(attributeName = "CreatedAt")
    private String createdAt; // ISO 8601 timestams

    @DynamoDBAttribute(attributeName = "Available")
    private boolean available; // Room availability

}