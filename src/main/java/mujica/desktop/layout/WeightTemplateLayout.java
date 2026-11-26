package mujica.desktop.layout;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

@CodeHistory(date = "2026/10/3")
public class WeightTemplateLayout extends ConstantGapLayout {

    @NotNull
    final WeightTemplate template;

    @NotNull
    final WeightTemplate.Active activeTemplate;

    final boolean reversePage;

    public WeightTemplateLayout(@NotNull WeightTemplate template, int gap, boolean transpose, boolean reversePage) {
        super(gap, transpose);
        this.template = template;
        this.activeTemplate = new WeightTemplate.Active(template);
        this.reversePage = reversePage;
    }

    @Override
    public Dimension minimumLayoutSize(@NotNull Container parent) {
        final int columnCount = template.getColumnCount();
        assert columnCount > 0;
        int allLine = 0;
        int allPage = 0;
        int currentLine = 0;
        int currentPage = 0;
        synchronized (parent.getTreeLock()) {
            int componentCount = parent.getComponentCount();
            for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
                int columnIndex = componentIndex % columnCount;
                if (columnIndex == 0) {
                    allLine = Math.max(allLine, currentLine);
                    currentLine = 0;
                    if (allPage == 0) {
                        allPage = currentPage;
                    } else {
                        allPage = allPage + gap + currentPage;
                    }
                    currentPage = 0;
                }
                Component child = parent.getComponent(componentIndex);
                if (!child.isVisible()) {
                    continue;
                }
                Dimension dimension = child.getPreferredSize();
                int line, page;
                if (transpose) {
                    page = dimension.width;
                    line = dimension.height;
                } else {
                    line = dimension.width;
                    page = dimension.height;
                }
                if (template.getShrinkWeight(columnIndex) != 0.0f) {
                    line = 0;
                }
                if (currentLine == 0) {
                    currentLine = line;
                } else {
                    currentLine = currentLine + gap + line;
                }
                currentPage = Math.max(currentPage, page);
            }
        }
        allLine = Math.max(allLine, currentLine);
        if (allPage == 0) {
            allPage = currentPage;
        } else {
            allPage = allPage + gap + currentPage;
        }
        final Insets insets = parent.getInsets();
        if (transpose) {
            return new Dimension(
                    insets.left + allPage + insets.right,
                    insets.top + allLine + insets.bottom
            );
        } else {
            return new Dimension(
                    insets.left + allLine + insets.right,
                    insets.top + allPage + insets.bottom
            );
        }
    }

    @Override
    public Dimension preferredLayoutSize(@NotNull Container parent) {
        final int columnCount = template.getColumnCount();
        assert columnCount > 0;
        int allLine = 0;
        int allPage = 0;
        int currentLine = 0;
        int currentPage = 0;
        synchronized (parent.getTreeLock()) {
            int componentCount = parent.getComponentCount();
            for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
                int columnIndex = componentIndex % columnCount;
                if (columnIndex == 0) {
                    allLine = Math.max(allLine, currentLine);
                    currentLine = 0;
                    if (allPage == 0) {
                        allPage = currentPage;
                    } else {
                        allPage = allPage + gap + currentPage;
                    }
                    currentPage = 0;
                }
                Component child = parent.getComponent(componentIndex);
                if (!child.isVisible()) {
                    continue;
                }
                Dimension dimension = child.getPreferredSize();
                int line, page;
                if (transpose) {
                    page = dimension.width;
                    line = dimension.height;
                } else {
                    line = dimension.width;
                    page = dimension.height;
                }
                if (currentLine == 0) {
                    currentLine = line;
                } else {
                    currentLine = currentLine + gap + line;
                }
                currentPage = Math.max(currentPage, page);
            }
        }
        allLine = Math.max(allLine, currentLine);
        if (allPage == 0) {
            allPage = currentPage;
        } else {
            allPage = allPage + gap + currentPage;
        }
        final Insets insets = parent.getInsets();
        if (transpose) {
            return new Dimension(
                    insets.left + allPage + insets.right,
                    insets.top + allLine + insets.bottom
            );
        } else {
            return new Dimension(
                    insets.left + allLine + insets.right,
                    insets.top + allPage + insets.bottom
            );
        }
    }

    @Override
    public Dimension maximumLayoutSize(@NotNull Container parent) {
        return null;
    }

    @Override
    public void layoutContainer(@NotNull Container parent) {

    }
}