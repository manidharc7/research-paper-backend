package com.researchhub.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.researchhub.entity.User;

import java.io.IOException;

public class RoleDeserializer extends JsonDeserializer<User.Role> {
    @Override
    public User.Role deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (value == null) {
            return null;
        }
        
        // Convert to uppercase and try to match enum
        try {
            return User.Role.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid role value: " + value + ". Valid values are: AUTHOR, REVIEWER, ADMIN", e);
        }
    }
}


