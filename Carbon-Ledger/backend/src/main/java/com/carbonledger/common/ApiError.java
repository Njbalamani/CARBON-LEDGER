package com.carbonledger.common;

import java.time.Instant;

public record ApiError(String message, String path, Instant timestamp, String code) {
    public static ApiError of(String message, String path, String code) {
        return new ApiError(message, path, Instant.now(), code);
    }
}
