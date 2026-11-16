package erp.app.product;

import erp.ErpManager;
import erp.app.exceptions.UnknownProductKeyException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.TextVisitor;
import erp.exceptions.UnknownProductException;

/**
 * Shows one product, given its identifier.
 */
class DoShowProduct extends Command<ErpManager> {

    DoShowProduct(ErpManager receiver) {
        super(Label.SHOW_PRODUCT, receiver);
        addIntegerField("id", Prompt.productId());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            _display.addLine(_receiver.showProduct(integerField("id"), new TextVisitor()));
        } catch (UnknownProductException e) {
            throw new UnknownProductKeyException(e.getId());
        }
    }

}
