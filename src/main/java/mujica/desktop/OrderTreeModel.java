package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.DirectSubclass;
import org.jetbrains.annotations.NotNull;

import javax.swing.event.TreeModelListener;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreePath;
import java.util.Arrays;
import java.util.List;

@CodeHistory(date = "2026/11/2")
@DirectSubclass({CharsetOrderTreeModel.class, CollationOrderTreeModel.class})
public abstract class OrderTreeModel implements TreeModel {

    @CodeHistory(date = "2026/10/18")
    static class OrdinalArray implements Comparable<OrdinalArray> {

        @NotNull
        final int[] ordinal;

        OrdinalArray(@NotNull int[] ordinal) {
            super();
            this.ordinal = ordinal;
        }

        @Override
        public int compareTo(@NotNull OrdinalArray that) {
            return Arrays.compare(this.ordinal, that.ordinal);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(ordinal);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof OrdinalArray && Arrays.equals(this.ordinal, ((OrdinalArray) obj).ordinal);
        }

        @NotNull
        @Override
        public String toString() {
            return Arrays.toString(ordinal);
        }
    }

    @CodeHistory(date = "2026/10/22")
    static class ConcatOrdinalArray extends OrdinalArray {

        @NotNull
        final String chars;

        ConcatOrdinalArray(@NotNull int[] ordinal, @NotNull String chars) {
            super(ordinal);
            this.chars = chars;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof ConcatOrdinalArray && Arrays.equals(this.ordinal, ((OrdinalArray) obj).ordinal);
        }

        @NotNull
        @Override
        public String toString() {
            return chars;
        }
    }

    @CodeHistory(date = "2026/10/23")
    static class SeparatedOrdinalArray extends OrdinalArray {

        @NotNull
        final String[] segments;

        final String separated;

        SeparatedOrdinalArray(@NotNull int[] ordinal, @NotNull String[] segments) {
            super(ordinal);
            this.segments = segments;
            // this.separated = Stream.of(items).collect(Collectors.joining(" "));
            this.separated = String.join(" ", segments);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof SeparatedOrdinalArray && Arrays.equals(this.ordinal, ((OrdinalArray) obj).ordinal);
        }

        @NotNull
        @Override
        public String toString() {
            return separated;
        }
    }

    @CodeHistory(date = "2026/10/17")
    interface Node {

        @NotNull
        List<?> getList();
    }

    @Override
    public int getChildCount(Object parent) {
        if (parent instanceof Node) {
            return ((Node) parent).getList().size();
        } else {
            return 0;
        }
    }

    @Override
    public Object getChild(Object parent, int index) {
        if (parent instanceof Node) {
            return ((Node) parent).getList().get(index);
        } else {
            throw new IndexOutOfBoundsException();
        }
    }

    @Override
    public int getIndexOfChild(Object parent, Object child) {
        if (parent instanceof Node) {
            return ((Node) parent).getList().indexOf(child);
        } else {
            return -1;
        }
    }

    @Override
    public boolean isLeaf(Object node) {
        return !(node instanceof Node);
    }

    @Override
    public void valueForPathChanged(TreePath path, Object newValue) {
        // immutable model
    }

    @Override
    public void addTreeModelListener(TreeModelListener l) {
        // immutable model
    }

    @Override
    public void removeTreeModelListener(TreeModelListener l) {
        // immutable model
    }
}
