package ru.blogback.myblogbackapp.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class TextUtil {

    private final static int MAX_PREVIEW_LENGTH = 128;

    public static String truncateText(String text) {
        if (text == null) {
            return "";
        }

        if (text.length() <= MAX_PREVIEW_LENGTH) {
            return text;
        }

        return text.substring(0, MAX_PREVIEW_LENGTH) + "…";
    }

    public static boolean isLongText(String text) {
        return text != null && text.length() > MAX_PREVIEW_LENGTH;
    }
}