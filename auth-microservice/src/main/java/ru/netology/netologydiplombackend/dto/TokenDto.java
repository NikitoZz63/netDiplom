package ru.netology.netologydiplombackend.dto;

public record TokenDto(
        Long userId,
        String token
) {
}
