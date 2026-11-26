package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;

import javax.swing.*;
import java.awt.*;

@CodeHistory(date = "2026/10/24")
public class LayoutPlaygroundsPane extends LazyContentPane {

    static final String[] PLAYGROUNDS = {
            "mujica.desktop.BorderLayoutPlayground",
            "mujica.desktop.BoxLayoutPlayground",
            "mujica.desktop.FlowLayoutPlayground",
    };

    static final String SUFFIX = "Playground";

    public LayoutPlaygroundsPane() {
        super();
        setName(getClass().getSimpleName());
        setLayout(new BorderLayout());
    }

    @Override
    public void load() {
        final JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.setName("tabbedPane");
        for (String playgroundClassName : PLAYGROUNDS) {
            String displayName = playgroundClassName;
            int dotIndex = displayName.lastIndexOf('.');
            if (dotIndex != -1) {
                displayName = displayName.substring(dotIndex + 1);
            }
            if (displayName.length() > SUFFIX.length() && displayName.endsWith(SUFFIX)) {
                displayName = displayName.substring(0, displayName.length() - SUFFIX.length());
            }
            try {
                LayoutPlayground playground = (LayoutPlayground) Class.forName(playgroundClassName).getConstructor().newInstance();
                tabbedPane.addTab(displayName, playground);
            } catch (Exception ignore) {}
        }
        add(tabbedPane, BorderLayout.CENTER);
        super.load();
    }

    public static void main(String[] args) {
        loadIntoFrameLater(CollationOrderPane::new);
    }
}
