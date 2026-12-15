package erp.app.basket;

import erp.ErpManager;
import erp.basket.Basket;
import pt.tecnico.uilib.menus.CommandException;

/** Adds an extra service to the purchase. Services combine, and may repeat. */
class DoAddService extends BasketCommand {

    DoAddService(ErpManager manager, Basket basket) {
        super(Label.ADD_SERVICE, manager, basket);
        addOptionField("service", Prompt.serviceToAdd(), options(manager.getAdditionalServices()));
    }

    @Override
    protected final void execute() throws CommandException {
        _manager.addService(_receiver, optionField("service"));
    }

}
