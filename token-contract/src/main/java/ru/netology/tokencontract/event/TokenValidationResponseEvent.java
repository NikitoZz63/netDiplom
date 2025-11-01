package ru.netology.tokencontract.event;

public record TokenValidationResponseEvent(
        boolean isValid,
        Long userId
) {
}
