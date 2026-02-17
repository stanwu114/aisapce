package com.aicollaboration.response;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for automatic response wrapping
 * Apply to controller methods to automatically wrap return values in ResponseResult
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiResponse {
    
    /**
     * Success message to use when wrapping the response
     */
    String message() default "Success";
    
    /**
     * Whether to wrap the response automatically
     */
    boolean wrap() default true;
}
