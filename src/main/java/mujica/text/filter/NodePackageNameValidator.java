package mujica.text.filter;

import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.ReferencePage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

@CodeHistory(date = "2026/10/31")
@ReferencePage(title = "package.json", href = "https://docs.npmjs.com/cli/v8/configuring-npm/package-json")
public class NodePackageNameValidator extends AbstractFormatValidator.IntervalForm {

    public static final NodePackageNameValidator INSTANCE = new NodePackageNameValidator();

    private static final FailureMessage EMPTY = new FailureMessage(
            "package name is an empty string",
            "包名是空字符串"
    );

    private static final FailureMessage LONG = new FailureMessage(
            "package name is too long",
            "包名太长"
    );

    private static final FailureMessage START = new FailureMessage(
            "names of package without scope can not begin with a dot or an underscore",
            "没有作用域的包名不能以点或下划线开头"
    );

    private static final FailureMessage UPPER = new FailureMessage(
            "package name contains upper case letter",
            "包名包含大写字母"
    );

    private static final FailureMessage URL = new FailureMessage(
            "package name contains non-URL-safe character",
            "包名包含不能出现在 URL 中的字符"
    );

    @NotNull
    @Override
    LocalizedFailureMessage get(@Nullable Locale locale, @NotNull CharSequence string, int startIndex, int endIndex) {
        {
            int length = endIndex - startIndex;
            if (length <= 0) {
                return localize(locale, EMPTY);
            }
            if (length > 214) {
                return localize(locale, LONG);
            }
        }
        for (int index = startIndex; index <= endIndex; index++) {
            int ch = string.charAt(index);
            if ('a' <= ch && ch <= 'z' || '0' <= ch && ch <= '9') {
                continue;
            }
            if ('A' <= ch && ch <= 'Z') {
                return localize(locale, UPPER);
            }
            if (index == startIndex && (ch == '.' || ch == '_')) {
                return localize(locale, START);
            }
            if ("@-".indexOf(ch) == -1) {
                return localize(locale, URL);
            }
        }
        return BooleanFailureMessage.SUCCESS;
    }
}
