package com.assessment.mutualfundmanager.exception;

import lombok.Data;

@Data
public class MutualFundManagerException extends RuntimeException {

    private final int statusCode;
    private final String errorType;

    public MutualFundManagerException(String message) {
        super(message);
        this.statusCode = 400;
        this.errorType = "Bad Request";
    }

    public MutualFundManagerException(String message, String errorType) {
        super(message);
        this.statusCode = 400;
        this.errorType = errorType;
    }

    public MutualFundManagerException(String message, int statusCode, String errorType) {
        super(message);
        this.statusCode = statusCode;
        this.errorType = errorType;
    }
}
