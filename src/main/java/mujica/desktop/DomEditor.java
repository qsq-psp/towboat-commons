package mujica.desktop;

import mujica.ds.common.EmptyEnumeration;
import mujica.reflect.modifier.CodeHistory;
import mujica.reflect.modifier.ReferenceCode;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.text.html.HTML;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Enumeration;
import java.util.Vector;

@CodeHistory(date = "2026/11/20")
public class DomEditor extends LazyContentPane {

    private static final Logger LOGGER = LoggerFactory.getLogger(DomEditor.class);

    @CodeHistory(date = "2026/11/21")
    private static abstract class Node implements MutableTreeNode {

        @Nullable
        Element parent;

        @Override
        @Nullable
        public Element getParent() {
            return parent;
        }

        @Override
        public void setParent(MutableTreeNode newParent) {
            parent = (Element) newParent;
        }

        @Override
        public void removeFromParent() {
            if (parent != null) {
                parent.remove(this);
            }
        }

        @Override
        public int getChildCount() {
            return 0;
        }

        @Override
        public TreeNode getChildAt(int childIndex) {
            throw new IndexOutOfBoundsException();
        }

        @Override
        public int getIndex(TreeNode node) {
            return -1;
        }

        @Override
        public boolean getAllowsChildren() {
            return false;
        }

        @Override
        public boolean isLeaf() {
            return true;
        }

        @Override
        public Enumeration<? extends TreeNode> children() {
            return new EmptyEnumeration<>();
        }

        @Override
        public void insert(MutableTreeNode child, int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void remove(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void remove(MutableTreeNode node) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setUserObject(Object object) {
            throw new UnsupportedOperationException();
        }
    }

    @CodeHistory(date = "2026/11/21")
    private static class Element extends Node {

        @NotNull
        String tag;

        final Vector<Node> children = new Vector<>();

        Element(@NotNull String tag) {
            super();
            this.tag = tag;
        }

        @Override
        public int getChildCount() {
            return children.size();
        }

        @Override
        public TreeNode getChildAt(int childIndex) {
            return children.get(childIndex);
        }

        @SuppressWarnings("SuspiciousMethodCalls")
        @Override
        public int getIndex(TreeNode node) {
            return children.indexOf(node);
        }

        @Override
        public boolean getAllowsChildren() {
            return true;
        }

        @Override
        public boolean isLeaf() {
            return false;
        }

        @Override
        public Enumeration<? extends TreeNode> children() {
            return children.elements();
        }

        @Override
        public void insert(MutableTreeNode newChild, int childIndex) {
            if (!(newChild instanceof Node)) {
                throw new IllegalArgumentException();
            }
            final Node newChildNode = (Node) newChild;
            final Element oldParent = newChildNode.getParent();
            if (oldParent != null) {
                oldParent.remove(newChildNode);
            }
            newChildNode.setParent(this);
            children.insertElementAt(newChildNode, childIndex);
        }

        @Override
        public void remove(int childIndex) {
            Node childNode = children.get(childIndex);
            if (childNode.getParent() != this) {
                throw new IllegalArgumentException();
            }
            children.removeElementAt(childIndex);
            childNode.setParent(null);
        }

        @Override
        public void remove(MutableTreeNode child) {
            if (!(child instanceof Node)) {
                throw new IllegalArgumentException();
            }
            final Node childNode = (Node) child;
            if (childNode.getParent() != this) {
                throw new IllegalArgumentException();
            }
            if (!children.removeElement(childNode)) {
                throw new IllegalArgumentException();
            }
            childNode.setParent(null);
        }

        @Override
        public void setUserObject(Object object) {
            if (object instanceof String) {
                tag = (String) object;
            } else {
                throw new IllegalArgumentException();
            }
        }

        @NotNull
        @Override
        public String toString() {
            return "<" + tag + "/>";
        }
    }

    @CodeHistory(date = "2026/11/22")
    private enum TextType {

        @ReferenceCode(groupId = "JDK", artifactId = "java.base", version = "12", fullyQualifiedName = "org.w3c.dom.Text")
        TEXT,

        @ReferenceCode(groupId = "JDK", artifactId = "java.base", version = "12", fullyQualifiedName = "org.w3c.dom.CDATASection")
        CDATA,

        @ReferenceCode(groupId = "JDK", artifactId = "java.base", version = "12", fullyQualifiedName = "org.w3c.dom.org.w3c.dom.Comment")
        COMMENT;

        private static final long serialVersionUID = 0x9CB7BD85D1DFF74FL;
    }

    @CodeHistory(date = "2026/11/21")
    private static class Text extends Node {

        @NotNull
        String chars;

        @NotNull
        TextType type;

        Text(@NotNull String chars, @NotNull TextType type) {
            super();
            this.chars = chars;
            this.type = type;
        }

        @Override
        public void setUserObject(Object object) {
            if (object instanceof String) {
                chars = (String) object;
            } else {
                throw new IllegalArgumentException();
            }
        }

        @NotNull
        @Override
        public String toString() {
            return "[" + type + "]" + chars;
        }
    }

    @CodeHistory(date = "2026/11/22")
    private static class Attribute extends Node {

        @NotNull
        String key;

        @NotNull
        String value;

        Attribute(@NotNull String key, @NotNull String value) {
            super();
            this.key = key;
            this.value = value;
        }

        @NotNull
        @Override
        public String toString() {
            return key + "=\"" + value + "\"";
        }
    }

    @NotNull
    private static ComboBoxModel<HTML.Tag> createTagNameComboBoxModel() {
        final Vector<HTML.Tag> tagNames = new Vector<>();
        int divIndex = -1;
        try {
            Class<HTML.Tag> clazz = HTML.Tag.class;
            for (Field field : clazz.getDeclaredFields()) {
                if ((field.getModifiers() & (Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL)) == (Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL) && clazz.equals(field.getType())) {
                    HTML.Tag tag = clazz.cast(field.get(null));
                    if ("div".equals(tag.toString().toLowerCase())) {
                        divIndex = tagNames.size();
                    }
                    tagNames.add(tag);
                }
            }
        } catch (ReflectiveOperationException e) {
            LOGGER.warn("", e);
        }
        final DefaultComboBoxModel<HTML.Tag> model = new DefaultComboBoxModel<>(tagNames);
        if (divIndex != -1) {
            model.setSelectedItem(tagNames.get(divIndex));
        }
        return model;
    }

    @NotNull
    private static ComboBoxModel<HTML.Attribute> createAttributeKeyComboBoxModel() {
        final Vector<HTML.Attribute> attributeKeys = new Vector<>();
        int colorIndex = -1;
        try {
            Class<HTML.Attribute> clazz = HTML.Attribute.class;
            for (Field field : clazz.getDeclaredFields()) {
                if ((field.getModifiers() & (Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL)) == (Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL) && clazz.equals(field.getType())) {
                    HTML.Attribute tag = clazz.cast(field.get(null));
                    if ("color".equals(tag.toString().toLowerCase())) {
                        colorIndex = attributeKeys.size();
                    }
                    attributeKeys.add(tag);
                }
            }
        } catch (ReflectiveOperationException e) {
            LOGGER.warn("", e);
        }
        final DefaultComboBoxModel<HTML.Attribute> model = new DefaultComboBoxModel<>(attributeKeys);
        if (colorIndex != -1) {
            model.setSelectedItem(attributeKeys.get(colorIndex));
        }
        return model;
    }

    @NotNull
    final TreeModel treeModel = new DefaultTreeModel(new Element("html"));

    @NotNull
    final ComboBoxModel<HTML.Tag> tagNameComboBoxModel = createTagNameComboBoxModel();

    @NotNull
    final ComboBoxModel<HTML.Attribute> attributeKeyComboBoxModel = createAttributeKeyComboBoxModel();

    @NotNull
    final ComboBoxModel<TextType> textTypeComboBoxModel = new DefaultComboBoxModel<>(TextType.values());

    JButton movePreviousButton;

    JButton moveNextButton;

    JButton moveParentButton;

    JButton dissolveButton;

    JButton deleteButton;

    JTextField attributeValueInput;

    JTextField textCharsInput;

    public DomEditor() {
        super();
    }

    @Override
    public void load() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        {
            JTree tree = new JTree(treeModel);
            tree.setName("domTree");
            tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
            JScrollPane scrollPane = new JScrollPane(tree);
            scrollPane.setName("scrollPane");
            add(scrollPane, BorderLayout.CENTER);
        }
        {
            JPanel actionPanel = new JPanel(null);
            actionPanel.setName("action");
            actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
            {
                JPanel commandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
                movePreviousButton = new JButton("previous");
                movePreviousButton.setName("movePreviousButton");
                movePreviousButton.addActionListener(this::movePrevious);
                commandPanel.add(movePreviousButton);
                moveNextButton = new JButton("next");
                moveNextButton.setName("moveNextButton");
                moveNextButton.addActionListener(this::moveNext);
                commandPanel.add(moveNextButton);
                moveParentButton = new JButton("parent");
                moveParentButton.setName("moveParentButton");
                moveParentButton.addActionListener(this::moveParent);
                commandPanel.add(moveParentButton);
                dissolveButton = new JButton("dissolve");
                dissolveButton.setName("dissolveButton");
                dissolveButton.addActionListener(this::dissolveNode);
                commandPanel.add(dissolveButton);
                deleteButton = new JButton("delete");
                deleteButton.setName("deleteButton");
                deleteButton.addActionListener(this::deleteNode);
                commandPanel.add(deleteButton);
                actionPanel.add(commandPanel);
            }
            {
                JPanel newElementPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
                newElementPanel.setName("newElement");
                {
                    JComboBox<HTML.Tag> tagNameComboBox = new JComboBox<>(tagNameComboBoxModel);
                    tagNameComboBox.setName("tagNameComboBox");
                    newElementPanel.add(tagNameComboBox);
                }
                {
                    JButton addElementButton = new JButton("add element");
                    addElementButton.setName("addElementButton");
                    addElementButton.addActionListener(this::addElement);
                    newElementPanel.add(addElementButton);
                }
                actionPanel.add(newElementPanel);
            }
            {
                JPanel newAttributePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
                newAttributePanel.setName("newAttribute");
                {
                    JComboBox<HTML.Attribute> attributeKeyComboBox = new JComboBox<>(attributeKeyComboBoxModel);
                    attributeKeyComboBox.setName("attributeKeyComboBox");
                    newAttributePanel.add(attributeKeyComboBox);
                }
                attributeValueInput = new JTextField();
                attributeValueInput.setName("attributeValueInput");
                newAttributePanel.add(attributeValueInput);
                {
                    JButton addAttributeButton = new JButton("add attribute");
                    addAttributeButton.setName("addAttributeButton");
                    addAttributeButton.addActionListener(this::addAttribute);
                    newAttributePanel.add(addAttributeButton);
                }
                actionPanel.add(newAttributePanel);
            }
            {
                JPanel newTextPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
                newTextPanel.setName("newText");
                {
                    JComboBox<TextType> textTypeComboBox = new JComboBox<>(textTypeComboBoxModel);
                    textTypeComboBox.setName("textTypeComboBox");
                    newTextPanel.add(textTypeComboBox);
                }
                textCharsInput = new JTextField();
                textCharsInput.setName("textCharsInput");
                newTextPanel.add(textCharsInput);
                {
                    JButton addTextButton = new JButton("add text");
                    addTextButton.setName("addTextButton");
                    addTextButton.addActionListener(this::addText);
                    newTextPanel.add(addTextButton);
                }
                actionPanel.add(newTextPanel);
            }
            add(actionPanel, BorderLayout.SOUTH);
        }
        super.load();
    }

    @Override
    public void unload() {
        super.unload();
        movePreviousButton = null;
        moveNextButton = null;
        moveParentButton = null;
        dissolveButton = null;
        deleteButton = null;
        attributeValueInput = null;
        textCharsInput = null;
    }

    void movePrevious(ActionEvent actionEvent) {
        //
    }

    void moveNext(ActionEvent actionEvent) {
        //
    }

    void moveParent(ActionEvent actionEvent) {
        //
    }

    void dissolveNode(ActionEvent actionEvent) {
        //
    }

    void deleteNode(ActionEvent actionEvent) {
        //
    }

    void addElement(ActionEvent actionEvent) {
        //
    }

    void addAttribute(ActionEvent actionEvent) {
        //
    }

    void addText(ActionEvent actionEvent) {
        //
    }
}
