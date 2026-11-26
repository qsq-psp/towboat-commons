package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.nio.charset.StandardCharsets;

@CodeHistory(date = "2026/10/24")
public class CharsetOrderPane extends LazyContentPane {

    JTree tree;

    JRadioButton oneCharRadioButton;

    JRadioButton multipleCharsRadioButton;

    JTextArea textArea;

    JLabel textAreaLengthLabel;

    static final String[] ONE_CHAR_PRESETS = {
            "零一二三四五六七八九十",
            "壹贰叁肆伍陆柒捌玖拾",
            "鼠牛虎兔龙蛇马羊猴鸡狗猪",
            "子丑寅卯辰巳午未申酉戌亥",
            "乾坎艮震巽离坤兑"
    };

    JPanel oneCharPresetsPanel;

    static final String[] MULTIPLE_CHARS_PRESETS = {
            "zero one two three four five six seven eight nine ten eleven twelve",
            "Sunday Monday Tuesday Wednesday Thursday Friday Saturday",
            "January February March April May June July August September October November December"
    };

    JPanel multipleCharsPresetsPanel;

    public CharsetOrderPane() {
        super();
        setName(getClass().getSimpleName());
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    void loadLeft() {
        tree = new JTree(new DefaultTreeModel(new DefaultMutableTreeNode()));
        tree.setName("charsetOrderTree");
        final JScrollPane scrollPane = new JScrollPane(
                tree,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.setName("treeScrollPane");
        add(scrollPane, BorderLayout.CENTER);
    }

    void loadRight() {
        final JPanel panel = new JPanel(null);
        panel.setName("rightPanel");
        panel.setLayout(new BoxLayout(panel, BoxLayout.PAGE_AXIS));
        {
            ButtonGroup group = new ButtonGroup();
            oneCharRadioButton = new JRadioButton("one char");
            oneCharRadioButton.setName("oneCharRadioButton");
            group.add(oneCharRadioButton);
            oneCharRadioButton.setSelected(true);
            panel.add(oneCharRadioButton);
            multipleCharsRadioButton = new JRadioButton("multiple chars");
            multipleCharsRadioButton.setName("multipleCharsRadioButton");
            group.add(multipleCharsRadioButton);
            panel.add(multipleCharsRadioButton);
        }
        textArea = new JTextArea();
        textArea.setName("textArea");
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(@NotNull DocumentEvent documentEvent) {
                onTextAreaChange();
            }
            @Override
            public void removeUpdate(@NotNull DocumentEvent documentEvent) {
                onTextAreaChange();
            }
            @Override
            public void changedUpdate(@NotNull DocumentEvent documentEvent) {
                onTextAreaChange();
            }
        });
        panel.add(textArea);
        {
            JPanel textAreaBottomPanel = new JPanel(new BorderLayout(10, 10));
            textAreaLengthLabel = new JLabel("0");
            textAreaLengthLabel.setName("textAreaLengthLabel");
            textAreaBottomPanel.add(textAreaLengthLabel, BorderLayout.WEST);
            JButton textAreaSubmitButton = new JButton("submit");
            textAreaSubmitButton.setName("textAreaSubmitButton");
            textAreaSubmitButton.addActionListener(actionEvent -> submitTextArea());
            textAreaBottomPanel.add(textAreaSubmitButton, BorderLayout.EAST);
            panel.add(textAreaBottomPanel);
        }
        {
            oneCharPresetsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            for (String preset : ONE_CHAR_PRESETS) {
                JButton presetButton = new JButton(preset);
                presetButton.setName("presetButton");
                presetButton.addActionListener(actionEvent -> {
                    if (textArea == null) {
                        return;
                    }
                    textArea.setText(preset);
                    onTextAreaChange();
                    submitTextArea();
                });
                oneCharPresetsPanel.add(presetButton);
            }
            panel.add(oneCharPresetsPanel);
        }
        add(panel, BorderLayout.EAST);
    }

    @Override
    public void load() {
        loadLeft();
        loadRight();
        super.load();
    }

    @Override
    public void unload() {
        super.unload();
        tree = null;
        oneCharRadioButton = null;
        multipleCharsRadioButton = null;
        textArea = null;
        textAreaLengthLabel = null;
        oneCharPresetsPanel = null;
        multipleCharsPresetsPanel = null;
    }

    void onTextAreaChange() {
        if (textArea == null || textAreaLengthLabel == null) {
            return;
        }
        textAreaLengthLabel.setText(String.valueOf(textArea.getText().length()));
    }

    void submitTextArea() {
        if (textArea == null) {
            return;
        }
        final String text = textArea.getText();
        if (text.isBlank()) {
            return;
        }
        if (oneCharRadioButton.isSelected()) {
            if (tree != null) {
                CharsetOrderTreeModel model = new CharsetOrderTreeModel(text);
                tree.setModel(model);
                tree.expandPath(model.pathFor(StandardCharsets.UTF_8));
                tree.expandPath(model.pathFor(StandardCharsets.UTF_16));
            }
        }
    }
}
