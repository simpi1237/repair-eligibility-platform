package com.example.repair;

public record ClientDataRowReport(
        long rowNumber,
        String planNumber,
        Status status,
        String reason
) {

    public enum Status {
        LOADED,
        CORRECTED,
        LEFT_OUT
    }
}