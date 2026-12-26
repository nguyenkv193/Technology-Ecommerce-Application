package com.project.techstore.user.dto;

import com.fasterxml.jackson.databind.util.StdConverter;

/** Match JavaScript trim() before Bean Validation checks the name length. */
public class FullNameConverter extends StdConverter<String, String> {
    private static boolean isSpace(char c) {
        return Character.isSpaceChar(c) || (c >= '\t' && c <= '\r') || c == '\uFEFF';
    }

    @Override
    public String convert(String name) {
        if (name == null) return null;
        int start = 0;
        int end = name.length();
        while (start < end && isSpace(name.charAt(start))) start++;
        while (end > start && isSpace(name.charAt(end - 1))) end--;
        return name.substring(start, end);
    }
}
