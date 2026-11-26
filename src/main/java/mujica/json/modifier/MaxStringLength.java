package mujica.json.modifier;

import mujica.reflect.modifier.CodeHistory;

import java.lang.annotation.*;

@CodeHistory(date = "2026/4/18")
@Documented
@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxStringLength {

    int value();
}
