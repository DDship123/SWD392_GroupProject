package com.sportbike.marketplace.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class CodeGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private CodeGenerator() {
    }

    public static String orderCode() {
        return "ORD-" + DATE.format(LocalDate.now()) + "-" + randomDigits(6);
    }

    public static String transactionCode() {
        return "TXN-" + System.currentTimeMillis() + "-" + randomDigits(4);
    }

    public static String reportCode() {
        return "INSP-" + DATE.format(LocalDate.now()) + "-" + randomDigits(6);
    }

    private static String randomDigits(int length) {
        StringBuilder value = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            value.append(RANDOM.nextInt(10));
        }
        return value.toString();
    }
}
