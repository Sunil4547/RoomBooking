package com.example.config;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DynamoDBConfig {

    private static final String REGION = "us-east-1"; // change to your region
    private static final String DYNAMODB_ENDPOINT = "http://localhost:8000"; // for local testing

    private static AmazonDynamoDB client;

    // Thread-safe singleton
    public static AmazonDynamoDB getClient() {
        if (client == null) {
            synchronized (DynamoDBConfig.class) {
                if (client == null) {
                    client = AmazonDynamoDBClientBuilder.standard()
                            //.withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(DYNAMODB_ENDPOINT, REGION)) // Uncomment for local DynamoDB
                            .withRegion(REGION)
                            .build();
                }
            }
        }
        return client;
    }
}