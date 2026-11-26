package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import javax.swing.event.TreeModelListener;
import javax.swing.text.View;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreePath;
import java.util.Objects;

@CodeHistory(date = "2026/11/20")
public class ViewTreeModel implements TreeModel {

    @NotNull
    final View root;

    public ViewTreeModel(@NotNull View root) {
        super();
        this.root = root;
    }

    @Override
    public Object getRoot() {
        return root;
    }

    @Override
    public int getChildCount(Object parent) {
        if (parent instanceof View) {
            return ((View) parent).getViewCount();
        } else {
            return 0;
        }
    }

    @Override
    public Object getChild(Object parent, int index) {
        if (parent instanceof View) {
            return ((View) parent).getView(index);
        } else {
            throw new IndexOutOfBoundsException();
        }
    }

    @Override
    public int getIndexOfChild(Object parent, Object child) {
        if (parent instanceof View) {
            View parentView = (View) parent;
            int count = parentView.getViewCount();
            for (int index = 0; index < count; index++) {
                if (Objects.equals(parentView.getView(index), child)) {
                    return index;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean isLeaf(Object node) {
        return false;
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
