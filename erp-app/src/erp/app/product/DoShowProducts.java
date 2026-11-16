package erp.app.product;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.TextVisitor;

/**
 * Shows every product, ordered by identifier.
 */
class DoShowProducts extends Command<ErpManager> {

    DoShowProducts(ErpManager receiver) {
        super(Label.SHOW_PRODUCTS, receiver);
    }

    @Override
    protected final void execute() {
        for (String product : _receiver.showProducts(new TextVisitor())) {
            _display.addLine(product);
        }
    }

}
