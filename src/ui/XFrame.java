package ui;

import javax.swing.JButton;
import javax.swing.JFrame;

public abstract class XFrame extends JFrame implements XListener {
    protected JButton createButton(String text, String action) {
        JButton btn = new JButton(text);
        btn.addActionListener(new XEventHandler(action, this));
        return btn;
    }
}
