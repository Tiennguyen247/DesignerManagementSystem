package ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class XEventHandler implements ActionListener {
    private final String action;
    private final XListener listener;

    public XEventHandler(String action, XListener listener) {
        this.action = action;
        this.listener = listener;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (listener != null) {
            listener.onAction(action);
        }
    }
}
