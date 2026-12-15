package erp.app.client;

import erp.ErpManager;
import erp.app.TextVisitor;
import erp.app.exceptions.UnknownClientKeyException;
import erp.exceptions.UnknownClientException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows the notifications a client has received since they were last shown,
 * in the order they were sent; showing them empties the client's inbox.
 */
class DoShowClientNotifications extends Command<ErpManager> {

    DoShowClientNotifications(ErpManager receiver) {
        super(Label.SHOW_CLIENT_NOTIFICATIONS, receiver);
        addStringField("email", Prompt.clientEMail());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            for (String line : _receiver.showClientNotifications(stringField("email"), new TextVisitor())) {
                _display.addLine(line);
            }
        } catch (UnknownClientException e) {
            throw new UnknownClientKeyException(e.getEmail());
        }
    }

}
