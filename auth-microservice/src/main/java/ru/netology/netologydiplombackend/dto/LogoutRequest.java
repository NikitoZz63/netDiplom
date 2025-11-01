package ru.netology.netologydiplombackend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LogoutRequest(
        @JsonProperty("auth-token") String authToken) {
}

