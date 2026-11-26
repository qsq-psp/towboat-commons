package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

@CodeHistory(date = "2026/10/9")
public class LazyMenuBar extends JMenuBar {

    private static final Logger LOGGER = LoggerFactory.getLogger(LazyMenuBar.class);

    @CodeHistory(date = "2026/10/9")
    private class LoadListener extends ComponentAdapter {

        boolean loaded = false;

        @Override
        public void componentShown(@NotNull ComponentEvent componentEvent) {
            LOGGER.debug("component shown {}", LazyMenuBar.this.getClass());
            if (!loaded) {
                loaded = true;
                load();
            }
            SwingUtilities.invokeLater(() -> removeComponentListener(this));
        }
    }

    public LazyMenuBar() {
        super();
        addComponentListener(new LoadListener());
    }

    public void load() {
        revalidate();
        repaint();
    }

    public void reload() {
        removeAll();
        load();
    }

    public void loadLater() {
        SwingUtilities.invokeLater(this::load);
    }

    public void reloadLater() {
        SwingUtilities.invokeLater(this::reload);
    }
}
