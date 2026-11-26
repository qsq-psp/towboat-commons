package mujica.desktop.layout;

import mujica.reflect.modifier.CodeHistory;

@CodeHistory(date = "2026/11/1")
public interface AlignmentSupplier {

    float childLayoutAlignment();

    float childAlignment();

    float parentAlignment();
}
