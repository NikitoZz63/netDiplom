package ru.netology.netologydiplombackend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthResponse(
        @JsonProperty("auth-token") String authToken) {
}
