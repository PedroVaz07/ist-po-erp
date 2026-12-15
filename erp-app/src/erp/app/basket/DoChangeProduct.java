package erp.app.basket;

import erp.ErpManager;
import erp.app.exceptions.ProductNotSuppliedException;
import erp.app.exceptions.UnknownProductKeyException;
import erp.basket.Basket;
import erp.basket.ChangeResult;
import erp.exceptions.UnknownProductException;
import erp.exceptions.UnsuppliedProductException;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Changes the units of a product in the basket: a positive amount adds, a
 * negative one subtracts, and emptying a line removes the product altogether.
 * One command therefore covers the whole editing of a basket's contents.
 */
class DoChangeProduct extends BasketCommand {

    DoChangeProduct(ErpManager manager, Basket basket) {
        super(Label.CHANGE_PRODUCT, manager, basket);
        addIntegerField("product", Prompt.productToChange());
        addIntegerField("amount", Prompt.amountToChange());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            int product = integerField("product");
            int amount = integerField("amount");

            ChangeResult result = _manager.changeProduct(_receiver, product, amount);
            switch (result.getOutcome()) {
                case CHANGED -> _display.addLine(Message.productChanged(product, result.getLineUnits()));
                case REMOVED -> _display.addLine(Message.productRemoved(product));
                case NOT_IN_BASKET -> _display.addLine(Message.productNotInBasket(product));
                case NOT_ENOUGH_INVENTORY -> _display.addLine(Message.notEnoughInventory(product));
            }
        } catch (UnknownProductException e) {
            throw new UnknownProductKeyException(e.getId());
        } catch (UnsuppliedProductException e) {
            throw new ProductNotSuppliedException(e.getIdCompany(), e.getIdProduct());
        }
    }

}
