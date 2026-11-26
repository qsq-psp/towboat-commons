package mujica.desktop;

import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.util.function.Supplier;

@CodeHistory(date = "2026/10/21")
public class FlowLayoutPlayground extends LayoutPlayground {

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

    static final String[] ALIGN_NAMES = {
            "left",
            "center",
            "right",
            "leading",
            "trailing"
    };

    int align;

    void setAlign(int align) {
        this.align = align;
        final Container target = this.target;
        if (target != null) {
            LayoutManager layout = target.getLayout();
            if (layout instanceof FlowLayout) {
                ((FlowLayout) layout).setAlignment(align);
                target.revalidate();
                target.repaint();
            }
        }
    }

    @NotNull
    JPanel buildAlignPanel() {
        final JPanel panel = new JPanel(null);
        panel.setName("alignPanel");
        panel.setBorder(BorderFactory.createTitledBorder("align"));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        final ButtonGroup buttonGroup = new ButtonGroup();
        final int length = ALIGN_NAMES.length;
        for (int index = 0; index < length; index++) {
            JRadioButton radioButton = new JRadioButton(ALIGN_NAMES[index]);
            radioButton.setName("alignRadioButton");
            buttonGroup.add(radioButton);
            int thisAlign = index;
            radioButton.setSelected(thisAlign == align);
            radioButton.addActionListener(actionEvent -> setAlign(thisAlign));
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
            FlowLayout flowLayout = new FlowLayout(
                    align,
                    horizontalGapModel.getNumber().intValue(),
                    verticalGapModel.getNumber().intValue()
            );
            JPanel target = new JPanel(flowLayout);
            changeListener = changeEvent -> {
                flowLayout.setHgap(horizontalGapModel.getNumber().intValue());
                flowLayout.setVgap(verticalGapModel.getNumber().intValue());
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
            interactive.add(buildAlignPanel());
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
