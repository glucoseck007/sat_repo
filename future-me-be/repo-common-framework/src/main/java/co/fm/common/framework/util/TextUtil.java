package co.fm.common.framework.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

/**
 * Common utilities for text processing that not existing in Apache commons.
 */
public class TextUtil {
    public static String fromCamelToKebab(String src) {
        return fromCamelTo(src, "-");
    }

    public static String fromCamelToSnake(String src) {
        return fromCamelTo(src, "_");
    }

    private static String fromCamelTo(String src, String separator) {
        if (StringUtils.isEmpty(src)) {
            return src;
        }
        final Matcher matcher = LazyPattern.PATTERN_CAMEL_REPLACEMENT.matcher(src);
        final List<String> listGroup = new ArrayList<>();
        while (matcher.find()) {
            String sub = matcher.group();
            listGroup.add(sub.toLowerCase());
        }
        return String.join(separator, listGroup);
    }

    private static class LazyPattern {
        private static final Pattern PATTERN_CAMEL_REPLACEMENT = Pattern.compile("(^[a-z0-9]+|[A-Z][a-z0-9]*)");
    }
}
