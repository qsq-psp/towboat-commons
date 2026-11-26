package mujica.text.sanitizer;

import mujica.reflect.modifier.AccessStructure;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.function.IntPredicate;

@CodeHistory(date = "2019/5/17", project = "coo", name = "CharacterEntityEscape")
@CodeHistory(date = "2021/3/29", project = "webbiton", name = "HtmlEncoder")
@CodeHistory(date = "2026/3/18")
public class EntityEscapeAppender extends CharSequenceAppender {

    private static final Logger LOGGER = LoggerFactory.getLogger(EntityEscapeAppender.class);

    @AccessStructure(online = false, local = true)
    @NotNull
    protected final HashMap<Character, String> map;

    public EntityEscapeAppender() {
        super();
        map = new HashMap<>();
        map.put('<', "&lt;");
        map.put('>', "&gt;");
        map.put('&', "&amp;");
    }

    @NotNull
    public EntityEscapeAppender putQuotation() {
        map.put('"', "&quot;");
        return this;
    }

    @NotNull
    public EntityEscapeAppender putBR() {
        map.put('\r', "");
        map.put('\n', "<br>");
        return this;
    }

    @NotNull
    public EntityEscapeAppender putSuperscript() {
        map.put('\u00b2', "<sup>2</sup>");
        map.put('\u00b3', "<sup>3</sup>");
        map.put('\u00b9', "<sup>1</sup>");
        map.put('\u2070', "<sup>0</sup>");
        map.put('\u2071', "<sup>i</sup>");
        map.put('\u2074', "<sup>4</sup>");
        map.put('\u2075', "<sup>5</sup>");
        map.put('\u2076', "<sup>6</sup>");
        map.put('\u2077', "<sup>7</sup>");
        map.put('\u2078', "<sup>8</sup>");
        map.put('\u2079', "<sup>9</sup>");
        map.put('\u207a', "<sup>+</sup>");
        map.put('\u207b', "<sup>-</sup>");
        map.put('\u207c', "<sup>=</sup>");
        return this;
    }

    public void load(@Nullable IntPredicate filter, boolean ifAbsent) {
        if (filter == null) {
            filter = ch -> true;
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                EntityEscapeAppender.class.getResourceAsStream("entity-escape.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                int spaceIndex = line.indexOf(' ');
                try {
                    int ch = Integer.parseUnsignedInt(line, 0, spaceIndex, 10);
                    if (ch <= Character.MAX_VALUE && filter.test(ch)) {
                        String str = '&' + line.substring(spaceIndex + 1) + ';';
                        if (ifAbsent) {
                            map.putIfAbsent((char) ch, str);
                        } else {
                            map.put((char) ch, str);
                        }
                    }
                } catch (RuntimeException e) {
                    LOGGER.warn("{}", line, e);
                }
            }
        } catch (Exception e) {
            LOGGER.error("", e);
        }
    }

    @Override
    public boolean isIdentity(@NotNull CharSequence string, int startIndex, int endIndex) {
        for (int index = startIndex; index < endIndex; index++) {
            String value = map.get(string.charAt(index));
            if (value != null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int deltaCharCount(@NotNull CharSequence string, int startIndex, int endIndex) {
        int count = 0;
        for (int index = startIndex; index < endIndex; index++) {
            String value = map.get(string.charAt(index));
            if (value != null) {
                count += value.length() - 1;
            }
        }
        return count;
    }

    @Override
    public int charEditDistance(@NotNull CharSequence string, int startIndex, int endIndex) {
        int distance = 0;
        for (int index = startIndex; index < endIndex; index++) {
            char key = string.charAt(index);
            String value = map.get(key);
            if (value != null) {
                distance += value.length();
                if (key == '&') {
                    distance--;
                }
            }
        }
        return distance;
    }

    void appendInterface(@NotNull CharSequence string, int startIndex, int endIndex, @NotNull Appendable appendable) throws IOException {
        int previousIndex = startIndex;
        for (int currentIndex = startIndex; currentIndex < endIndex; currentIndex++) {
            char key = string.charAt(currentIndex);
            String value = map.get(key);
            if (value != null) {
                if (previousIndex < currentIndex) {
                    appendable.append(string, previousIndex, currentIndex);
                }
                appendable.append(value);
                previousIndex = currentIndex + 1;
            }
        }
        if (previousIndex < endIndex) {
            appendable.append(string, previousIndex, endIndex);
        }
    }

    @Override
    public void append(char ch, @NotNull StringBuilder out) {
        final String value = map.get(ch);
        if (value != null) {
            out.append(value);
        } else {
            out.append(ch);
        }
    }

    @Override
    public void append(@NotNull CharSequence string, @NotNull StringBuilder out) {
        append(string, 0, string.length(), out);
    }

    @Override
    public void append(@NotNull CharSequence string, int startIndex, int endIndex, @NotNull StringBuilder out) {
        try {
            appendInterface(string, startIndex, endIndex, out);
        } catch (IOException e) {
            LOGGER.error("should not happen", e);
        }
    }

    @Override
    public void append(char ch, @NotNull StringBuffer out) {
        final String value = map.get(ch);
        if (value != null) {
            out.append(value);
        } else {
            out.append(ch);
        }
    }

    @Override
    public void append(@NotNull CharSequence string, @NotNull StringBuffer out) {
        append(string, 0, string.length(), out);
    }

    @Override
    public void append(@NotNull CharSequence string, int startIndex, int endIndex, @NotNull StringBuffer out) {
        try {
            appendInterface(string, startIndex, endIndex, out);
        } catch (IOException e) {
            LOGGER.error("should not happen", e);
        }
    }

    @Override
    public void print(@NotNull CharSequence string, @NotNull PrintStream out) {
        print(string, 0, string.length(), out);
    }

    @Override
    public void print(@NotNull CharSequence string, int startIndex, int endIndex, @NotNull PrintStream out) {
        try {
            appendInterface(string, startIndex, endIndex, out);
        } catch (IOException e) {
            LOGGER.error("should not happen", e);
        }
    }

    @Override
    public void print(char ch, @NotNull PrintStream out) {
        final String value = map.get(ch);
        if (value != null) {
            out.append(value);
        } else {
            out.append(ch);
        }
    }
}
