package com.navalha.common;

import java.util.UUID;

/** Generates string identifiers (PKs are text columns to accept seed IDs and UUIDs). */
public final class Ids {

    private Ids() {
    }

    public static String newId() {
        return UUID.randomUUID().toString();
    }

    public static String newId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
