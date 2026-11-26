package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Locale;

@CodeHistory(date = "2026/10/13")
public class LocaleContentTreesPane extends LazyContentPane {

    @NotNull
    static ArrayList<Locale> filterLocales(@NotNull Locale[] array) {
        final ArrayList<Locale> list = new ArrayList<>(array.length);
        for (Locale item : array) {
            if ("TW".equals(item.getCountry())) {
                continue;
            }
            list.add(item);
        }
        return list;
    }

    public LocaleContentTreesPane() {
        super();
        setName(getClass().getSimpleName());
        setLayout(new BorderLayout());
    }

    @Override
    public void load() {
        final JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.setName("tabbedPane");
        for (LocaleContentTreeModel.ContentType type : LocaleContentTreeModel.ContentType.values()) {
            tabbedPane.addTab(type.displayName, new LocaleContentTreeModel.ContentPane(type));
        }
        add(tabbedPane, BorderLayout.CENTER);
        super.load();
    }
}
