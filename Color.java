package com.bbinverse.legendary;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class Color {
    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();
    private Color() {}
    public static Component component(String input) { return SERIALIZER.deserialize(input == null ? "" : input); }
    public static String text(String input) { return input == null ? "" : input.replace('&', '§'); }
}
