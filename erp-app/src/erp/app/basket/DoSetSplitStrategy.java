package erp.app.basket;

import erp.ErpManager;
import erp.basket.Basket;
import pt.tecnico.uilib.menus.CommandException;

/** Chooses how the purchase will be split into orders. */
class DoSetSplitStrategy extends BasketCommand {

    DoSetSplitStrategy(ErpManager manager, Basket basket) {
        super(Label.SET_SPLIT_STRATEGY, manager, basket);
        addOptionField("strategy", Prompt.splitStrategy(), options(manager.getSplitStrategies()));
    }

    @Override
    protected final void execute() throws CommandException {
        _manager.setSplitStrategy(_receiver, optionField("strategy"));
    }

}
