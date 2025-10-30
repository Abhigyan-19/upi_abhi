package com.upi.api.dto;
import java.time.Instant;
public record TransactionResponse(Long id, Instant timestamp, String fromUpi, String toUpi, String amount, String status, String reference) {}
