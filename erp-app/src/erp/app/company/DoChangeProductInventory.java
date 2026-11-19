package erp.app.company;

import erp.ErpManager;
import erp.app.exceptions.UnknownCompanyKeyException;
import erp.app.exceptions.UnknownProductKeyException;
import erp.exceptions.UnknownCompanyException;
import erp.exceptions.UnknownProductException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Changes what a company holds of a product — the amount is added to its
 * inventory and the factor replaces the previous one — starting the supply if
 * the company did not offer the product yet.
 *
 * <p>Reaching zero units only makes the product unavailable at that company: the
 * product itself stays in the system.</p>
 */
class DoChangeProductInventory extends Command<ErpManager> {

    DoChangeProductInventory(ErpManager receiver) {
        super(Label.CHANGE_PRODUCT_INVENTORY, receiver);
        addIntegerField("company", Prompt.companyId());
        addIntegerField("product", erp.app.product.Prompt.productId());
        addIntegerField("amount", Prompt.amountToUpdate());
        addRealField("factor", Prompt.priceFactor());
    }

    @Override
    protected final void execute() throws CommandException {
        int companyId = integerField("company");
        int productId = integerField("product");

        try {
            boolean changed = _receiver.changeInventory(companyId, productId, 
                                integerField("amount"), realField("factor"));

            if (changed) {
                _display.addLine(Message.supplySuccessful(companyId, productId));
            } else {
                _display.addLine(Message.cannotChangeInventory(productId));
            }
        } catch (UnknownCompanyException e) {
            throw new UnknownCompanyKeyException(e.getId());
        } catch (UnknownProductException e) {
            throw new UnknownProductKeyException(e.getId());
        }
    }

}
