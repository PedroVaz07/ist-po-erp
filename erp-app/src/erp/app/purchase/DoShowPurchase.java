package erp.app.purchase;

import erp.ErpManager;
import erp.app.TextVisitor;
import erp.app.exceptions.UnknownPurchaseKeyException;
import erp.exceptions.UnknownPurchaseException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/** Shows a purchase followed by each of its orders in detail. */
class DoShowPurchase extends Command<ErpManager> {

    DoShowPurchase(ErpManager receiver) {
        super(Label.SHOW_PURCHASE, receiver);
        addIntegerField("id", Prompt.purchaseId());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            _display.addLine(_receiver.showPurchase(integerField("id"), new TextVisitor()));
        } catch (UnknownPurchaseException e) {
            throw new UnknownPurchaseKeyException(e.getId());
        }
    }

}
