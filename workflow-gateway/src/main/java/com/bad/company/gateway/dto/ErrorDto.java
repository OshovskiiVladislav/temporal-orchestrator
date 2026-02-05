package com.bad.company.gateway.dto;

public record ErrorDto(String id, String error, String message, String code) {

    public ErrorDto(String id, String error, String message) {
        this(id, error, message, null);
    }

}
