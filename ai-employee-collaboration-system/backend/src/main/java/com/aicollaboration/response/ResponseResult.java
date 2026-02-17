package com.aicollaboration.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Generic response wrapper for all API responses
 * @param <T> The type of data being returned
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseResult<T> {
    
    /**
     * Response code (e.g., 200, 400, 500)
     */
    private Integer code;
    
    /**
     * Response message
     */
    private String message;
    
    /**
     * Response data
     */
    private T data;
    
    /**
     * Response timestamp
     */
    private LocalDateTime timestamp;
    
    /**
     * Create a successful response with data
     */
    public static <T> ResponseResult<T> success(T data) {
        return new ResponseResult<>(200, "Success", data, LocalDateTime.now());
    }
    
    /**
     * Create a successful response with custom message
     */
    public static <T> ResponseResult<T> success(String message, T data) {
        return new ResponseResult<>(200, message, data, LocalDateTime.now());
    }
    
    /**
     * Create a successful response without data
     */
    public static <T> ResponseResult<T> success() {
        return new ResponseResult<>(200, "Success", null, LocalDateTime.now());
    }
    
    /**
     * Create an error response
     */
    public static <T> ResponseResult<T> error(Integer code, String message) {
        return new ResponseResult<>(code, message, null, LocalDateTime.now());
    }
    
    /**
     * Create an error response with default 500 code
     */
    public static <T> ResponseResult<T> error(String message) {
        return new ResponseResult<>(500, message, null, LocalDateTime.now());
    }
}
