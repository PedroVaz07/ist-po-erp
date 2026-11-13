package erp.app.client;

import erp.ErpManager;
import erp.exceptions.InvalidRegistrationException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exceptions.ClientRegistrationFailedException;

/**
 * Registers a client. The e-mail address is its identifier, so it must be new.
 */
class DoRegisterClient extends Command<ErpManager> {

    DoRegisterClient(ErpManager receiver) {
        super(Label.REGISTER_CLIENT, receiver);
        addStringField("name", Prompt.clientName());
        addStringField("email", Prompt.clientEMail());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            String client = _receiver.registerClient(stringField("name"), stringField("email"));
            _display.addLine(Message.registrationSuccessful(client));
        } catch (InvalidRegistrationException e) {
            throw new ClientRegistrationFailedException(stringField("name"), stringField("email"));
        }
    }

}
