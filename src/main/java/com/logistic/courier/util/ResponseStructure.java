package com.logistic.courier.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Simple response body used by every endpoint.
 * Example: { "statusCode": 200, "message": "...", "data": { ... } }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseStructure<T> {

    private int statusCode;
    private String message;
    private T data;
}
