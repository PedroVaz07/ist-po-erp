package erp.app.product;

import java.util.List;

import erp.ErpManager;
import erp.app.TextVisitor;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Searches the products with one of the criteria offered by the core, showing
 * the ones that match the given term, ordered by identifier.
 */
class DoPerformSearch extends Command<ErpManager> {

    DoPerformSearch(ErpManager receiver) {
        super(Label.PERFORM_SEARCH, receiver);
        addOptionField("criterion", Prompt.searchCriterion(), options(receiver.getSearchCriteria()));
        addStringField("term", Prompt.searchTerm());
    }

    @Override
    protected final void execute() throws CommandException {
        List<String> products = _receiver.search(optionField("criterion"), stringField("term"),
                new TextVisitor());
        for (String product : products) {
            _display.addLine(product);
        }
    }

    /**
     * The option array for a form field, from a list of keys given by the façade.
     */
    private static String[] options(List<String> keys) {
        return keys.toArray(String[]::new);
    }

}