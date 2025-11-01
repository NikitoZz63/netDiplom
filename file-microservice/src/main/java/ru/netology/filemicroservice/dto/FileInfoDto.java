package ru.netology.filemicroservice.dto;

public record FileInfoDto(
        String filename,
        Long size
) {
}
