package erp.app.company;

import java.util.List;

import erp.ErpManager;
import erp.app.TextVisitor;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Shows every company, ordered by identifier.
 */
class DoShowCompanies extends Command<ErpManager> {

    DoShowCompanies(ErpManager receiver) {
        super(Label.SHOW_COMPANIES, receiver);
    }

    @Override
    protected final void execute() throws CommandException {
        List<String> companies = _receiver.showCompanies(new TextVisitor());
        for (String company : companies) {
            _display.addLine(company);
        }
    }
}
