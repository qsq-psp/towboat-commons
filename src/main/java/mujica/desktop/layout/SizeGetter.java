package mujica.desktop.layout;

import mujica.reflect.modifier.CodeHistory;

import java.awt.*;
import java.util.function.Function;

@CodeHistory(date = "2026/10/26")
@FunctionalInterface
public interface SizeGetter extends Function<Component, Dimension> {

    @Override
    Dimension apply(Component component);

    SizeGetter ZERO = component -> new Dimension(0, 0);

    SizeGetter MINIMUM = Component::getMinimumSize;

    SizeGetter PREFERRED = Component::getPreferredSize;

    SizeGetter MAXIMUM = Component::getMaximumSize;

    SizeGetter INFINITY = component -> new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
}
