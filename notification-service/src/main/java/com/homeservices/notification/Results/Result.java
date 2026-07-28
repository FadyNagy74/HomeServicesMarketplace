package com.homeservices.notification.Results;

public class Result<T> {
    private boolean isSuccess;
    private String message;
    private T value;

    public Result(boolean isSuccess, T value, String message) {
        this.isSuccess = isSuccess;
        this.message = message;
        this.value = value;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public void setSuccess(boolean isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getMessage() {
        return message;
    }

    public void getMessage(String message) {
        this.message = message;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }
}