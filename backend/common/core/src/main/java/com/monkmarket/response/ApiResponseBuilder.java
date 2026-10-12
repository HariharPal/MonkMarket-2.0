package com.monkmarket.response;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.time.LocalDateTime;

public final class ApiResponseBuilder {

    // private initialization
    private ApiResponseBuilder(){

    }


    public static <T> ApiResponse<T> success(String message,T data) {return success(message, data, null);}
    public static <T> ApiResponse<T> success(String message,T data,Object metadata) {
        return build(
                true,
                HttpStatus.OK,
                message,
                data,
                metadata
        );
    }

    public static <T> ApiResponse<T> created(String message, T data) {
        return created(message, data, null);
    }
    public static <T> ApiResponse<T> created(String message, T data, Object metadata) {
        return build(
                true,
                HttpStatus.CREATED,
                message,
                data,
                metadata
        );
    }

    public static <T> ApiResponse<T> accepted(String message, T data) {
        return accepted(message, data, null);
    }
    public static <T> ApiResponse<T> accepted(String message, T data, Object metadata ) {
        return build(
                true,
                HttpStatus.ACCEPTED,
                message,
                data,
                metadata
        );
    }

    public static ApiResponse<Void> badRequest(String message) {
        return badRequest(message, null);
    }
    public static ApiResponse<Void> badRequest(String message,Object metadata) {
        return build(
                false,
                HttpStatus.BAD_REQUEST,
                message,
                null,
                metadata
        );
    }

    public static ApiResponse<Void> unauthorized(String message) {
        return unauthorized(message, null);
    }
    public static ApiResponse<Void> unauthorized(String message, Object metadata) {
        return build(
                false,
                HttpStatus.UNAUTHORIZED,
                message,
                null,
                metadata
        );
    }


    public static ApiResponse<Void> forbidden(String message) {
        return forbidden(message, null);
    }
    public static ApiResponse<Void> forbidden(String message, Object metadata) {
        return build(
                false,
                HttpStatus.FORBIDDEN,
                message,
                null,
                metadata
        );
    }

    public static ApiResponse<Void> notFound(String message) {
        return notFound(message, null);
    }
    public static ApiResponse<Void> notFound(String message,Object metadata) {
        return build(
                false,
                HttpStatus.NOT_FOUND,
                message,
                null,
                metadata
        );
    }


    public static ApiResponse<Void> error(HttpStatus status, String message, Object metadata) {
        return build(false, status, message, null, metadata);
    }

    private static <T> ApiResponse<T> build(boolean success, HttpStatus status, String message, T data, Object metadata) {

        return ApiResponse.<T>builder()
                .success(success)
                .status(status.value())
                .message(message)
                .data(data)
                .timestamp(Instant.now().toString())
                .metadata(metadata)
                .build();
    }





}
