package erp.app.company;

import erp.ErpManager;
import erp.app.TextVisitor;
import erp.app.exceptions.UnknownCompanyKeyException;
import erp.exceptions.UnknownCompanyException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows the clients that have bought from a company, ordered by identifier
 * (their e-mail address).
 */
class DoShowCompanyClients extends Command<ErpManager> {

    DoShowCompanyClients(ErpManager receiver) {
        super(Label.SHOW_COMPANY_CLIENTS, receiver);
        addIntegerField("id", Prompt.companyId());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            for (String client : _receiver.showCompanyClients(integerField("id"), new TextVisitor())) {
                _display.addLine(client);
            }
        } catch (UnknownCompanyException e) {
            throw new UnknownCompanyKeyException(e.getId());
        }
    }

}
