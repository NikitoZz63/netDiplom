package ru.netology.filemicroservice.dto;

import org.springframework.core.io.Resource;

public record FileDownloadDto(
        String contentType,
        Resource fileResource
) {

}
