package erp.app.company;

import erp.ErpManager;
import erp.exceptions.InvalidRegistrationException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exceptions.CompanyRegistrationFailedException;

/**
 * Registers a company; its identifier is assigned automatically.
 */
class DoRegisterCompany extends Command<ErpManager> {

    DoRegisterCompany(ErpManager receiver) {
        super(Label.REGISTER_COMPANY, receiver);
        addStringField("name", Prompt.companyName());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            int companyID = _receiver.registerCompany(stringField("name"));
            _display.addLine(Message.registrationSuccessful(companyID));
        } catch (InvalidRegistrationException e) {
            throw new CompanyRegistrationFailedException(stringField("name"));
        }
    }

}
