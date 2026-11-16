package erp.app.product;

import java.util.List;

import erp.ErpManager;
import erp.app.exceptions.ProductRegistrationFailedException;
import erp.exceptions.InvalidRegistrationException;
import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Registers a product in the system's global registry. The extra fields of the
 * imported type are only asked for once that type is chosen, so a new product
 * type only adds its own branch here.
 */
class DoRegisterProduct extends Command<ErpManager> {

    DoRegisterProduct(ErpManager receiver) {
        super(Label.REGISTER_PRODUCT, receiver);
        addOptionField("type", Prompt.productType(), options(receiver.getProductTypes()));
        addStringField("name", Prompt.productName());
        addIntegerField("price", Prompt.basePrice());
        addOptionField("category", Prompt.productCategory(), options(receiver.getCategories()));
        addIntegerField("delay", Prompt.baseDelay());
    }

    @Override
    protected final void execute() throws CommandException {
        try {
            int id;
            switch (optionField("type")) {
                case "NACIONAL":
                    id = _receiver.registerNationalProduct(stringField("name"), optionField("category"),
                            integerField("price"), integerField("delay"));
                    break;
                case "IMPORTADO":
                    String country = Form.requestString(Prompt.originCountry());
                    double tax = Form.requestReal(Prompt.customsTax());
                    id = _receiver.registerImportedProduct(stringField("name"), optionField("category"),
                            integerField("price"), integerField("delay"), country, tax);
                    break;
                default:
                    throw new ProductRegistrationFailedException(stringField("name"));
            }
            _display.addLine(Message.registrationSuccessful(id));
        } catch (InvalidRegistrationException e) {
            throw new ProductRegistrationFailedException(stringField("name"));
        }
    }

    /**
     * The option array for a form field, from a list of keys given by the façade.
     */
    private static String[] options(List<String> keys) {
        return keys.toArray(String[]::new);
    }

}