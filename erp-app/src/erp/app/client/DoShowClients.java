package erp.app.client;

import java.util.List;

import erp.ErpManager;
import erp.app.TextVisitor;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows every client, ordered by name and then by identifier.
 */
class DoShowClients extends Command<ErpManager> {

    DoShowClients(ErpManager receiver) {
        super(Label.SHOW_CLIENTS, receiver);
    }

    @Override
    protected final void execute() {
        List<String> clients = _receiver.showClients(new TextVisitor());
        for (String client : clients) {
            _display.addLine(client);
        }
    }

}
