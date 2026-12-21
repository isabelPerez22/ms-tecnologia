package com.onclass.tecnologia.infrastructure.entrypoints.dto;

import java.time.Instant;

public record ErrorResponse(String code, String message, Instant timestamp) {
}
