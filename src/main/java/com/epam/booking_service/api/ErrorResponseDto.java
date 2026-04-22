package com.epam.booking_service.api;

import java.time.LocalDateTime;

public record ErrorResponseDto(
        String message,
        String details,
        LocalDateTime timestamp
) {
}
