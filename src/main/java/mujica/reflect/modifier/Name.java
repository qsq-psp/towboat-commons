package mujica.reflect.modifier;

import java.lang.annotation.*;

@CodeHistory(date = "2021/12/24", project = "infrastructure", name = "KeyName")
@CodeHistory(date = "2022/6/11", project = "Ultramarine", name = "JsonName")
@CodeHistory(date = "2022/10/13", project = "Ultramarine", name = "LocaleName")
@CodeHistory(date = "2025/3/3")
@ReferenceCode(groupId = "cn.hutool", artifactId = "hutool-core", version = "5.8.47", fullyQualifiedName = "cn.hutool.core.annotation.Alias")
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
@Repeatable(NameCollection.class)
public @interface Name {

    String value();

    /**
     * @return "reflect", "json", "xml", "en", "zh", etc
     */
    String language() default "reflect";
}
