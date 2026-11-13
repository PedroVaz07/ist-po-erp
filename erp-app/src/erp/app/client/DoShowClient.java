package erp.app.client;

import erp.ErpManager;
import erp.app.TextVisitor;
import erp.app.exceptions.ClientRegistrationFailedException;
import erp.app.exceptions.UnknownClientKeyException;
import erp.exceptions.InvalidRegistrationException;
import erp.exceptions.UnknownClientException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
//FIXME maybe import classes

/**
 * Shows one client, given its identifier (an e-mail address).
 */
class DoShowClient extends Command<ErpManager> {

    DoShowClient(ErpManager receiver) {
        super(Label.SHOW_CLIENT, receiver);
        addStringField("email", Prompt.clientEMail());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            String text = _receiver.showClient(stringField("email"), new TextVisitor());
            _display.addLine(text);
        } catch (UnknownClientException e) {
            throw new UnknownClientKeyException(e.getEmail());
        }
    }

}
