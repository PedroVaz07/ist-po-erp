package erp.app.company;

import erp.ErpManager;
import erp.app.TextVisitor;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.exceptions.UnknownCompanyException;
import erp.app.exceptions.UnknownCompanyKeyException;

/**
 * Shows one company, given its identifier.
 */
class DoShowCompany extends Command<ErpManager> {

    DoShowCompany(ErpManager receiver) {
        super(Label.SHOW_COMPANY, receiver);
        addIntegerField("id", Prompt.companyId());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            String text = _receiver.showCompany(integerField("id"), new TextVisitor());
            _display.addLine(text);
        } catch (UnknownCompanyException e) {
            throw new UnknownCompanyKeyException(e.getId());
        }
    }

}
