package com.dactilokids.api.common;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;

public record ApiError(
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC") Instant timestamp,
    int status,
    String error,
    String message,
    String path) {}
