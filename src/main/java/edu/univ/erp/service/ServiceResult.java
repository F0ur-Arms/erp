package edu.univ.erp.service;

/**
 * Result object for service operations
 */
public class ServiceResult {
    private final boolean success;
    private final String message;
    private final Object data;

    private ServiceResult(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static ServiceResult success(String message) {
        return new ServiceResult(true, message, null);
    }

    public static ServiceResult success(String message, Object data) {
        return new ServiceResult(true, message, data);
    }

    public static ServiceResult error(String message) {
        return new ServiceResult(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Object getData() { return data; }
}

