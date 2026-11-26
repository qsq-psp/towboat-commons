package mujica.desktop.layout;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

@CodeHistory(date = "2026/10/15")
public enum Alignment {

    STRETCH, BASELINE,
    CENTER, START, END,
    FROM_CHILD_LAYOUT, FROM_CHILD, FROM_PARENT;

    private static final long serialVersionUID = 0x3817C1E90CF1F1BBL;

    /**
     * @return local data
     */
    public long collect(@NotNull Component component, @NotNull Dimension dimension, boolean transpose) {
        if (transpose) {
            return dimension.width;
        } else if (this == BASELINE) {
            int ascent = component.getBaseline(dimension.width, dimension.height);
            if (ascent < 0 || ascent > dimension.height) {
                ascent = dimension.height;
            }
            long descent = dimension.height - ascent;
            return (descent << 32) | ascent;
        } else {
            return dimension.height;
        }
    }

    /**
     * @return next global data
     */
    public long reduce(long global, long local) {
        if (this == BASELINE) {
            int ascent = Math.max((int) global, (int) local);
            int descent = Math.max((int) (global >> 32), (int) (local >> 32));
            return (((long) descent) << 32) | ascent;
        } else {
            return Math.max(global, local);
        }
    }

    /**
     * @return start (low) and extent (high)
     */
    public long apply(long global, long local, @NotNull AlignmentSupplier alignmentSupplier) {
        int extent;
        int start;
        switch (this) {
            default:
            case STRETCH:
                extent = (int) global;
                start = 0;
                break;
            case BASELINE:
                extent = ((int) local) + ((int) (local >> 32));
                start = ((int) global) - ((int) local);
                break;
            case CENTER:
                extent = (int) local;
                start = (((int) global) - extent) >>> 1;
                break;
            case START:
                extent = (int) local;
                start = 0;
                break;
            case END:
                extent = (int) local;
                start = (((int) global) - extent);
                break;
            case FROM_CHILD_LAYOUT:
                extent = (int) local;
                start = (int) (alignmentSupplier.childLayoutAlignment() * (((int) global) - extent));
                break;
            case FROM_CHILD:
                extent = (int) local;
                start = (int) (alignmentSupplier.childAlignment() * (((int) global) - extent));
                break;
            case FROM_PARENT:
                extent = (int) local;
                start = (int) (alignmentSupplier.parentAlignment() * (((int) global) - extent));
                break;
        }
        return (((long) extent) << 32) | start;
    }

    @Deprecated
    public long reduce(long data, @NotNull Component component, @NotNull Dimension dimension, boolean transpose) {
        if (transpose) {
            return Math.max(data, dimension.width);
        } else if (this == BASELINE) {
            int ascent = component.getBaseline(dimension.width, dimension.height);
            if (ascent < 0 || ascent > dimension.height) {
                ascent = dimension.height;
            }
            int descent = dimension.height - ascent;
            return (Math.max(data >>> 32, descent) << 32) | (0xffffffffL & Math.max(0xffffffffL & data, ascent));
        } else {
            return Math.max(data, dimension.height);
        }
    }
}
