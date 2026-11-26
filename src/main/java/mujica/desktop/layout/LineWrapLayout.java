package mujica.desktop.layout;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

@CodeHistory(date = "2026/10/31")
public class LineWrapLayout extends ConstantGapLayout {

    final boolean reverseLine, reversePage;

    public LineWrapLayout(int gap, boolean transpose, boolean reverseLine, boolean reversePage) {
        super(gap, transpose);
        this.reverseLine = reverseLine;
        this.reversePage = reversePage;
    }

    @Override
    public Dimension minimumLayoutSize(@NotNull Container parent) {
        int allLine = 0;
        int allPage = 0;
        synchronized (parent.getTreeLock()) {
            int componentCount = parent.getComponentCount();
            for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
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
                if (line <= 0 || page <= 0) {
                    continue;
                }
                allLine = Math.max(allLine, line);
                if (allPage == 0) {
                    allPage = page;
                } else {
                    allPage = allPage + gap + page;
                }
            }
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
        return minimumLayoutSize(parent);
    }

    @Override
    public Dimension maximumLayoutSize(@NotNull Container parent) {
        int allLine = 0;
        int allPage = 0;
        synchronized (parent.getTreeLock()) {
            int componentCount = parent.getComponentCount();
            for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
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
                if (line <= 0 || page <= 0) {
                    continue;
                }
                if (allLine == 0) {
                    allLine = line;
                } else {
                    allLine = allLine + gap + line;
                }
                allPage = Math.max(allPage, page);
            }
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
    public void layoutContainer(@NotNull Container parent) {
        int startLine, endLine, positionPage;
        {
            Dimension dimension = parent.getSize();
            Insets insets = parent.getInsets();
            if (transpose) {
                if (reverseLine) {
                    startLine = dimension.height - insets.bottom;
                    endLine = insets.top;
                } else {
                    startLine = insets.top;
                    endLine = dimension.height - insets.bottom;
                }
                if (reversePage) {
                    positionPage = dimension.width - insets.right;
                } else {
                    positionPage = insets.left;
                }
            } else {
                if (reverseLine) {
                    startLine = dimension.width - insets.right;
                    endLine = insets.left;
                } else {
                    startLine = insets.left;
                    endLine = dimension.width - insets.right;
                }
                if (reversePage) {
                    positionPage = dimension.height - insets.bottom;
                } else {
                    positionPage = insets.top;
                }
            }
        }
        synchronized (parent.getTreeLock()) {
            int positionLine = startLine;
            int thisPage = 0;
            int componentCount = parent.getComponentCount();
            for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
                Component child = parent.getComponent(componentIndex);
                if (!child.isVisible()) {
                    continue;
                }
                Dimension dimension = child.getPreferredSize();
                int dimensionLine, dimensionPage;
                if (transpose) {
                    dimensionPage = dimension.width;
                    dimensionLine = dimension.height;
                } else {
                    dimensionLine = dimension.width;
                    dimensionPage = dimension.height;
                }
                if (dimensionLine <= 0 || dimensionPage <= 0) {
                    continue;
                }
                if (thisPage > 0 && dimensionLine > Math.abs(positionLine - endLine)) {
                    thisPage += gap;
                    if (reversePage) {
                        positionPage -= thisPage;
                    } else {
                        positionPage += thisPage;
                    }
                    positionLine = startLine;
                    thisPage = 0;
                }
                if (reverseLine) {
                    positionLine -= dimensionLine;
                }
                if (reversePage) {
                    positionPage -= dimensionPage;
                }
                if (transpose) {
                    child.setBounds(positionPage, positionLine, dimensionPage, dimensionLine);
                } else {
                    child.setBounds(positionLine, positionPage, dimensionLine, dimensionPage);
                }
                if (reversePage) {
                    positionPage += dimensionPage;
                }
                if (reverseLine) {
                    positionLine -= gap;
                } else {
                    positionLine = positionLine + gap + dimensionLine;
                }
                thisPage = Math.max(thisPage, dimensionPage);
            }
        }
    }
}
