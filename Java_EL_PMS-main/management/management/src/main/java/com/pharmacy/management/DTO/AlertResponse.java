package com.pharmacy.management.DTO;

public record AlertResponse(String type, String message, Integer stockId, String drugName) {
}
