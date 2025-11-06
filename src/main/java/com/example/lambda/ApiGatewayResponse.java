package com.example.lambda;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.Map;

public class ApiGatewayResponse {

    private final int statusCode;
    private final String body;
    private final Map<String, String> headers;
    private final boolean isBase64Encoded;

    private ApiGatewayResponse(Builder builder) {
        this.statusCode = builder.statusCode;
        this.body = builder.body;
        this.headers = builder.headers;
        this.isBase64Encoded = builder.isBase64Encoded;
    }

    public int getStatusCode() { return statusCode; }
    public String getBody() { return body; }
    public Map<String, String> getHeaders() { return headers; }
    public boolean getIsBase64Encoded() { return isBase64Encoded; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
        private int statusCode = 200;
        private Map<String, String> headers = Collections.singletonMap("Content-Type", "application/json");
        private String body;
        private boolean isBase64Encoded = false;

        public Builder setStatusCode(int statusCode) {
            this.statusCode = statusCode;
            return this;
        }

        public Builder setHeaders(Map<String, String> headers) {
            this.headers = headers;
            return this;
        }

        public Builder setObjectBody(Object objectBody) {
            try {
                this.body = OBJECT_MAPPER.writeValueAsString(objectBody);
            } catch (Exception e) {
                throw new RuntimeException("Failed to serialize object body", e);
            }
            return this;
        }

        public Builder setBody(String body) {
            this.body = body;
            return this;
        }

        public Builder setBase64Encoded(boolean base64Encoded) {
            this.isBase64Encoded = base64Encoded;
            return this;
        }

        public ApiGatewayResponse build() {
            return new ApiGatewayResponse(this);
        }
    }
}