package mujica.io.stream;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.io.FilterWriter;
import java.io.Writer;

@CodeHistory(date = "2026/11/5")
public class CsvToHtmlWriter extends FilterWriter {

    public CsvToHtmlWriter(@NotNull Writer out) {
        super(out);
    }
}
