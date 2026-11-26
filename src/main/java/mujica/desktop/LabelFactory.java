package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import mujica.text.sanitizer.EntityEscapeAppender;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;

@CodeHistory(date = "2026/11/7")
public final class LabelFactory {

    @NotNull
    public static JLabel forText(@NotNull String name, @NotNull String text) {
        final JLabel label = new JLabel();
        label.setName(name);
        label.putClientProperty("html.disable", true); // defined in javax.swing.plaf.basic.BasicHTML
        label.setText(text);
        return label;
    }

    @NotNull
    public static JLabel forText(@NotNull String text) {
        return forText("text", text);
    }

    @NotNull
    public static JLabel forColor(@NotNull String name, @NotNull Color color) {
        final JLabel label = new JLabel();
        label.setName(name);
        label.putClientProperty("html.disable", true); // defined in javax.swing.plaf.basic.BasicHTML
        // todo: ColorIcon
        return label;
    }

    @NotNull
    public static JLabel forColor(@NotNull Color color) {
        return forColor("color", color);
    }

    @NotNull
    public static String htmlForOrderedList(@NotNull List<?> list) {
        final StringBuilder sb = new StringBuilder();
        final EntityEscapeAppender appender = new EntityEscapeAppender();
        sb.append("<html><ol>");
        for (Object item : list) {
            sb.append("<li>");
            appender.append(Objects.toString(item), sb);
            sb.append("</li>");
        }
        sb.append("</ol></html>");
        return sb.toString();
    }

    @NotNull
    public static JLabel forOrderedList(@NotNull String name, @NotNull List<?> list) {
        final JLabel label = new JLabel(htmlForOrderedList(list));
        label.setName(name);
        return label;
    }

    @NotNull
    public static JLabel forOrderedList(@NotNull List<?> list) {
        return forOrderedList("orderedList", list);
    }

    @NotNull
    public static String htmlForThisClass(@NotNull Class<?> clazz) {
        return "";
    }

    @NotNull
    public static String htmlForSuperClasses(@NotNull Class<?> clazz) {
        return "";
    }

    private LabelFactory() {
        super();
    }
}
