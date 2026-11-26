package mujica.text.number;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;

@CodeHistory(date = "2018/7/9", project = "existence", name = "DoubleToStringConverter")
@CodeHistory(date = "2025/2/25", name = "DecimalToStringFunction")
@CodeHistory(date = "2026/3/18")
public interface DecimalAppender extends Serializable {

    void append(float value, @NotNull StringBuilder out);

    void append(double value, @NotNull StringBuilder out);

    void append(@NotNull BigDecimal value, @NotNull StringBuilder out);
}
