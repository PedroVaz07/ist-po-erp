package erp.app.company;

import java.util.List;

import erp.ErpManager;
import erp.app.TextVisitor;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.exceptions.UnknownCompanyException;
import erp.app.exceptions.UnknownCompanyKeyException;

/**
 * Shows what a company supplies: units, price factor and selling price.
 */
class DoShowCompanyProducts extends Command<ErpManager> {

    DoShowCompanyProducts(ErpManager receiver) {
        super(Label.SHOW_COMPANY_PRODUCTS, receiver);
        addIntegerField("id", Prompt.companyId());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            List<String> products = _receiver.showCompanyProducts(integerField("id"), new TextVisitor());
            for (String product : products) {
                _display.addLine(product);
            }
        } catch (UnknownCompanyException e) {
            throw new UnknownCompanyKeyException(e.getId());
        }
    }

}
