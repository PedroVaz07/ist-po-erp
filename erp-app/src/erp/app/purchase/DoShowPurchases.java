package erp.app.purchase;

import erp.ErpManager;
import erp.app.PurchaseSummaryVisitor;
import pt.tecnico.uilib.menus.Command;

/**
 * Shows every purchase (its summary line only), ordered by identifier.
 */
class DoShowPurchases extends Command<ErpManager> {

    DoShowPurchases(ErpManager receiver) {
        super(Label.SHOW_PURCHASES, receiver);
    }

    @Override
    protected final void execute() {
        for (String purchase : _receiver.showPurchases(new PurchaseSummaryVisitor())) {
            _display.addLine(purchase);
        }
    }

}
