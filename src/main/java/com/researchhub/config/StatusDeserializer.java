package com.researchhub.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.researchhub.entity.User;

import java.io.IOException;

public class StatusDeserializer extends JsonDeserializer<User.Status> {
    @Override
    public User.Status deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (value == null) {
            return null;
        }
        
        // Convert to uppercase and try to match enum
        try {
            return User.Status.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid status value: " + value + ". Valid values are: ACTIVE, INACTIVE", e);
        }
    }
}


