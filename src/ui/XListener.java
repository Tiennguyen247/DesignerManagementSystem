package ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class XListener implements ActionListener, ListSelectionListener {
    private final String actionEventCode;

    public XListener(String actionEventCode) {
        this.actionEventCode = actionEventCode;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (actionEventCode != null) {
            EventHandlerCatalog.dispatch(actionEventCode);
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            EventHandlerCatalog.dispatch(EventCatalog.EVT_ROW_SELECTED);
        }
    }

}
