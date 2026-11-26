package mujica.desktop.layout;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

@CodeHistory(date = "2026/10/31")
public class CalculatedWeightLayout extends ConstantGapLayout {

    final int columnCount;

    final boolean reverseLine, reversePage;

    protected CalculatedWeightLayout(int columnCount, int gap, boolean transpose, boolean reverseLine, boolean reversePage) {
        super(gap, transpose);
        this.columnCount = columnCount;
        this.reverseLine = reverseLine;
        this.reversePage = reversePage;
    }

    @NotNull
    Dimension layoutSize(@NotNull Container parent, @NotNull SizeGetter sizeGetter) {
        long allLine = 0L;
        long allPage = 0L;
        if (columnCount > 0) {
            long thisLine = 0L;
            int thisPage = 0;
            synchronized (parent.getTreeLock()) {
                int componentCount = parent.getComponentCount();
                for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
                    int columnIndex = componentIndex % columnCount;
                    if (columnIndex == 0) {
                        allLine = Math.max(allLine, thisLine);
                        thisLine = 0L;
                        if (allPage == 0L) {
                            allPage = thisPage;
                        } else {
                            allPage = allPage + gap + thisPage;
                        }
                        thisPage = 0;
                    }
                    Component child = parent.getComponent(componentIndex);
                    if (!child.isVisible()) {
                        continue;
                    }
                    Dimension dimension = sizeGetter.apply(child);
                    int line, page;
                    if (transpose) {
                        page = dimension.width;
                        line = dimension.height;
                    } else {
                        line = dimension.width;
                        page = dimension.height;
                    }
                    if (thisLine == 0L) {
                        thisLine = line;
                    } else {
                        thisLine = thisLine + gap + line;
                    }
                    thisPage = Math.max(thisPage, page);
                }
            }
            allLine = Math.max(allLine, thisLine);
            if (allPage == 0) {
                allPage = thisPage;
            } else {
                allPage = allPage + gap + thisPage;
            }
        } else {
            synchronized (parent.getTreeLock()) {
                int componentCount = parent.getComponentCount();
                for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
                    Component child = parent.getComponent(componentIndex);
                    if (!child.isVisible()) {
                        continue;
                    }
                    Dimension dimension = sizeGetter.apply(child);
                    int line, page;
                    if (transpose) {
                        page = dimension.width;
                        line = dimension.height;
                    } else {
                        line = dimension.width;
                        page = dimension.height;
                    }
                    if (allLine == 0L) {
                        allLine = line;
                    } else {
                        allLine = allLine + gap + line;
                    }
                    allPage = Math.max(allPage, page);
                }
            }
        }
        final Insets insets = parent.getInsets();
        if (transpose) {
            return new Dimension(
                    (int) (insets.left + allPage + insets.right),
                    (int) (insets.top + allLine + insets.bottom)
            );
        } else {
            return new Dimension(
                    (int) (insets.left + allLine + insets.right),
                    (int) (insets.top + allPage + insets.bottom)
            );
        }
    }

    @Override
    public Dimension minimumLayoutSize(@NotNull Container parent) {
        return layoutSize(parent, SizeGetter.MINIMUM);
    }

    @Override
    public Dimension preferredLayoutSize(@NotNull Container parent) {
        return layoutSize(parent, SizeGetter.PREFERRED);
    }

    @Override
    public Dimension maximumLayoutSize(@NotNull Container parent) {
        return layoutSize(parent, SizeGetter.MAXIMUM);
    }

    void layoutCountedColumns(@NotNull Container parent, int allLinePosition, int pagePosition, int lineExtent) {
        int thisLinePosition = allLinePosition;
        final int[] preferredLine = new int[columnCount];
        final int[] extremeLine = new int[columnCount];
        synchronized (parent.getTreeLock()) {
            int componentCount = parent.getComponentCount();
            for (int baseIndex = 0; baseIndex < componentCount; baseIndex += columnCount) {
                int columnLimit = Math.min(columnCount, componentCount - baseIndex);
                int thisPage = 0;
                int gapCount = 0;
                for (int columnIndex = 0; columnIndex < columnLimit; columnIndex++) {
                    Component child = parent.getComponent(baseIndex + columnIndex);
                    if (child.isVisible()) {
                        Dimension dimension = child.getPreferredSize();
                        int line, page;
                        if (transpose) {
                            page = dimension.width;
                            line = dimension.height;
                        } else {
                            line = dimension.width;
                            page = dimension.height;
                        }
                        preferredLine[columnIndex] = line;
                        if (line > 0) {
                            gapCount++;
                        } else {
                            continue;
                        }
                        thisPage = Math.max(thisPage, page);
                    } else {
                        preferredLine[columnIndex] = 0;
                    }
                }
                if (gapCount == 0) {
                    continue;
                }
                gapCount--;
                if (reversePage) {
                    pagePosition -= thisPage;
                }
                for (int columnIndex = 0; columnIndex < columnLimit; columnIndex++) {
                    Component child = parent.getComponent(baseIndex + columnIndex);
                    int line = preferredLine[columnIndex];
                    if (line > 0) {
                        if (reverseLine) {
                            thisLinePosition -= line;
                        }
                        if (transpose) {
                            child.setBounds(pagePosition, thisLinePosition, thisPage, line);
                        } else {
                            child.setBounds(thisLinePosition, pagePosition, line, thisPage);
                        }
                        if (!reverseLine) {
                            thisLinePosition += line;
                        }
                    } else {
                        if (transpose) {
                            child.setBounds(pagePosition, thisLinePosition, 0, 0);
                        } else {
                            child.setBounds(thisLinePosition, pagePosition, 0, 0);
                        }
                    }
                }
                if (!reversePage) {
                    pagePosition += thisPage;
                }
            }
        }
    }

    void layoutAutoColumns(@NotNull Container parent, int allLinePosition, int pagePosition, int lineExtent) {

    }

    @Override
    public void layoutContainer(@NotNull Container parent) {
        final Insets insets = parent.getInsets();
        int allLinePosition, pagePosition, lineExtent;
        {
            Dimension dimension = parent.getSize();
            if (transpose) {
                if (reverseLine) {
                    allLinePosition = dimension.height - insets.bottom;
                } else {
                    allLinePosition = insets.top;
                }
                if (reversePage) {
                    pagePosition = dimension.width - insets.right;
                } else {
                    pagePosition = insets.left;
                }
                lineExtent = dimension.height - insets.top - insets.bottom;
            } else {
                if (reverseLine) {
                    allLinePosition = dimension.width - insets.right;
                } else {
                    allLinePosition = insets.left;
                }
                if (reversePage) {
                    pagePosition = dimension.height - insets.bottom;
                } else {
                    pagePosition = insets.top;
                }
                lineExtent = dimension.width - insets.left - insets.right;
            }
        }
        if (columnCount > 0) {
            layoutCountedColumns(parent, allLinePosition, pagePosition, lineExtent);
        } else {
            layoutAutoColumns(parent, allLinePosition, pagePosition, lineExtent);
        }
    }
}
