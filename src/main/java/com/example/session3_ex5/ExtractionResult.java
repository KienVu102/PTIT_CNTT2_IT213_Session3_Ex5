package com.example.session3_ex5;

public record ExtractionResult(
        String fullName,
        String email,
        String phoneNumber,
        String address,
        String status
) {

    public static ExtractionResult fallback() {
        return new ExtractionResult(
                "UNKNOWN",
                "unknown@example.com",
                "UNKNOWN",
                "UNKNOWN",
                "FALLBACK"
        );
    }
}
