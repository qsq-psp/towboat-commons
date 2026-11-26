package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.util.function.Supplier;

@CodeHistory(date = "2026/10/19")
public class BorderLayoutPlayground extends LayoutPlayground {

    @NotNull
    final SpinnerNumberModel horizontalGapModel = new SpinnerNumberModel(10, 0, 100, 1);

    @NotNull
    final SpinnerNumberModel verticalGapModel = new SpinnerNumberModel(10, 0, 100, 1);

    ChangeListener changeListener;

    void uninstallListener() {
        final ChangeListener changeListener = this.changeListener;
        if (changeListener != null) {
            this.changeListener = null;
            horizontalGapModel.removeChangeListener(changeListener);
            verticalGapModel.removeChangeListener(changeListener);
        }
    }

    @NotNull
    @Override
    JPanel buildMiscPanel() {
        final JPanel panel = super.buildMiscPanel();
        {
            JPanel horizontalGapPanel = new JPanel(new BorderLayout(10, 10));
            horizontalGapPanel.setName("horizontalGapPanel");
            horizontalGapPanel.add(new JLabel("horizontal gap"), BorderLayout.WEST);
            horizontalGapPanel.add(new JSpinner(horizontalGapModel), BorderLayout.CENTER);
            panel.add(horizontalGapPanel);
        }
        {
            JPanel verticalGapPanel = new JPanel(new BorderLayout(10, 10));
            verticalGapPanel.setName("verticalGapPanel");
            verticalGapPanel.add(new JLabel("vertical gap"), BorderLayout.WEST);
            verticalGapPanel.add(new JSpinner(verticalGapModel), BorderLayout.CENTER);
            panel.add(verticalGapPanel);
        }
        return panel;
    }

    static final String[] CONSTRAINTS = new String[] {
            BorderLayout.NORTH,
            BorderLayout.SOUTH,
            BorderLayout.EAST,
            BorderLayout.WEST,
            BorderLayout.CENTER,
            BorderLayout.BEFORE_FIRST_LINE,
            BorderLayout.AFTER_LAST_LINE,
            BorderLayout.BEFORE_LINE_BEGINS,
            BorderLayout.AFTER_LINE_ENDS
    };

    @NotNull
    JPanel buildConstraintPanel() {
        final JPanel panel = new JPanel(null);
        panel.setName("constraintPanel");
        panel.setBorder(BorderFactory.createTitledBorder("constraint"));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        final ButtonGroup buttonGroup = new ButtonGroup();
        for (String string : CONSTRAINTS) {
            JRadioButton radioButton = new JRadioButton(string);
            radioButton.setName("constraintRadioButton");
            buttonGroup.add(radioButton);
            radioButton.setSelected(BorderLayout.CENTER.equals(string));
            radioButton.addActionListener(actionEvent -> setConstraint(string));
            panel.add(radioButton);
        }
        return panel;
    }

    @Override
    public void load() {
        uninstallListener();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        {
            BorderLayout borderLayout = new BorderLayout(
                    horizontalGapModel.getNumber().intValue(),
                    verticalGapModel.getNumber().intValue()
            );
            JPanel target = new JPanel(borderLayout);
            changeListener = changeEvent -> {
                borderLayout.setHgap(horizontalGapModel.getNumber().intValue());
                borderLayout.setVgap(verticalGapModel.getNumber().intValue());
                target.revalidate();
                target.repaint();
            };
            horizontalGapModel.addChangeListener(changeListener);
            verticalGapModel.addChangeListener(changeListener);
            target.setName("target");
            Supplier<Border> borderSupplier = this.borderSupplier;
            if (borderSupplier != null) {
                target.setBorder(borderSupplier.get());
            }
            add(target, BorderLayout.CENTER);
            this.target = target;
        }
        {
            JPanel interactive = new JPanel(new GridLayout(1, 4, 10, 10));
            interactive.setName("interactive");
            interactive.add(buildMiscPanel());
            interactive.add(buildBorderSupplierPanel());
            interactive.add(buildAddComponentPanel());
            interactive.add(buildConstraintPanel());
            add(interactive, BorderLayout.SOUTH);
        }
        super.load();
    }

    @Override
    public void unload() {
        uninstallListener();
        super.unload();
    }
}
