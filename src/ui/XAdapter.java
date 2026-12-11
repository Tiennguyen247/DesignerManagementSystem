package ui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class XAdapter extends MouseAdapter {
    private final XFrame frame;

    public XAdapter(XFrame frame) {
        this.frame = frame;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
            frame.handleActionDemo();
        } else if (e.getButton() == MouseEvent.BUTTON3) {
            frame.handleWindowClosing();
        }
    }

    public WindowAdapter asWindowAdapter() {
        return new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                frame.handleWindowClosing();
            }
        };
    }
}
