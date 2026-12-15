package erp;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import erp.basket.Basket;
import erp.basket.ChangeResult;
import erp.exceptions.ImportFileException;
import erp.exceptions.InsufficientInventoryException;
import erp.exceptions.InvalidRegistrationException;
import erp.exceptions.MissingFileAssociationException;
import erp.exceptions.UnavailableFileException;
import erp.exceptions.UnknownClientException;
import erp.exceptions.UnknownCompanyException;
import erp.exceptions.UnknownProductException;
import erp.exceptions.UnknownPurchaseException;
import erp.exceptions.UnrecognizedEntryException;
import erp.exceptions.UnsuppliedProductException;

/**
 * The façade of the ERP core: the single entry point through which the
 * application interacts with the domain.
 *
 * <p>
 * <b>Façade</b> pattern. Besides saving and loading the state, every method
 * delegates to the {@code Erp}.
 * </p>
 */
public class ErpManager {

    /** The object doing all the actual work. */
    private Erp _erp = new Erp();

    /** The file associated with the current state, or null if none. */
    private String _filename = null;

    // --- persistence -------------------------------------------------------

    /**
     * Saves the state to the associated file, if it has changed.
     *
     * @throws MissingFileAssociationException if no file is associated yet.
     * @throws IOException                     if the file cannot be written.
     */
    public void save() throws MissingFileAssociationException, IOException {
        if (_filename == null) {
            throw new MissingFileAssociationException();
        }
        if (!_erp.hasChanges()) {
            return;
        }
        try (var oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(_filename)))) {
            oos.writeObject(_erp);
        }
        _erp.markSaved();
    }

    /**
     * Associates a file with the state and saves it there.
     *
     * @param filename the file's name.
     * @throws MissingFileAssociationException if no file is associated.
     * @throws IOException                     if the file cannot be written.
     */
    public void saveAs(String filename) throws MissingFileAssociationException, IOException {
        _filename = filename;
        save();
    }

    /**
     * Replaces the state with the one saved in a file, which becomes the
     * associated file.
     *
     * @param filename the file's name.
     * @throws UnavailableFileException if the file cannot be read.
     */
    public void load(String filename) throws UnavailableFileException {
        try (var ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(filename)))) {
            _erp = (Erp) ois.readObject();
            _filename = filename;
            _erp.markSaved();
        } catch (IOException | ClassNotFoundException e) {
            throw new UnavailableFileException(filename);
        }
    }

    /** @return whether the state changed since it was last saved or loaded. */
    public boolean hasChanges() {
        return _erp.hasChanges();
    }

    /**
     * Imports the entities described in a text file.
     *
     * @param filename the file's name (nothing is done if null or empty).
     * @throws ImportFileException if the file cannot be read or has invalid data.
     */
    public void importFile(String filename) throws ImportFileException {
        try {
            if (filename != null && !filename.isEmpty()) {
                _erp.importFile(filename);
            }
        } catch (IOException | UnrecognizedEntryException | InvalidRegistrationException | UnknownCompanyException
                | UnknownProductException e) {
            throw new ImportFileException(filename, e);
        }
    }

    // --- date --------------------------------------------------------------

    /** @param days the number of days to advance (non-positive values have no effect). */
    public void advanceDate(int days) {
        _erp.advanceDate(days);
    }

    /** @return the current date. */
    public int currentDate() {
        return _erp.currentDate();
    }

    // --- companies ---------------------------------------------------------

    /**
     * @param name the company's name.
     * @return the new company's identifier.
     * @throws InvalidRegistrationException if the name is invalid.
     */
    public int registerCompany(String name) throws InvalidRegistrationException {
        return _erp.registerCompany(name).getId();
    }

    /**
     * @param id      the company's identifier.
     * @param visitor the visitor that produces the description.
     * @return the company's description.
     * @throws UnknownCompanyException if there is no such company.
     */
    public String showCompany(int id, EntityVisitor visitor) throws UnknownCompanyException {
        return _erp.showCompany(id, visitor);
    }

    /**
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of all companies.
     */
    public List<String> showCompanies(EntityVisitor visitor) {
        return _erp.showCompanies(visitor);
    }

    /**
     * @param companyId the company's identifier.
     * @param visitor   the visitor that produces the descriptions.
     * @return the descriptions of the clients who bought from the company.
     * @throws UnknownCompanyException if there is no such company.
     */
    public List<String> showCompanyClients(int companyId, EntityVisitor visitor) throws UnknownCompanyException {
        return _erp.showCompanyClients(companyId, visitor);
    }

    // --- clients -----------------------------------------------------------

    /**
     * @param name  the client's name.
     * @param email the client's e-mail address (its identifier).
     * @return the new client's identifier.
     * @throws InvalidRegistrationException if the data is invalid or the e-mail
     *                                      is already registered.
     */
    public String registerClient(String name, String email) throws InvalidRegistrationException {
        return _erp.registerClient(name, email).getEmail();
    }

    /**
     * @param email   the client's e-mail address.
     * @param visitor the visitor that produces the description.
     * @return the client's description.
     * @throws UnknownClientException if there is no such client.
     */
    public String showClient(String email, EntityVisitor visitor) throws UnknownClientException {
        return _erp.showClient(email, visitor);
    }

    /**
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of all clients.
     */
    public List<String> showClients(EntityVisitor visitor) {
        return _erp.showClients(visitor);
    }

    /**
     * Describes the notifications a client has not yet seen, and forgets them.
     *
     * @param email   the client's e-mail address.
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of the notifications, in the order they were sent.
     * @throws UnknownClientException if there is no such client.
     */
    public List<String> showClientNotifications(String email, EntityVisitor visitor)
            throws UnknownClientException {
        return _erp.showClientNotifications(email, visitor);
    }

    // --- products ----------------------------------------------------------

    /**
     * @param name      the product's name.
     * @param category  the product's category.
     * @param basePrice the product's base price.
     * @param eta       the product's delivery time, in days.
     * @return the new product's identifier.
     * @throws InvalidRegistrationException if the data is invalid.
     */
    public int registerNationalProduct(String name, String category, int basePrice, int eta)
            throws InvalidRegistrationException {
        return _erp.registerNationalProduct(name, category, basePrice, eta).getId();
    }

    /**
     * @param name      the product's name.
     * @param category  the product's category.
     * @param basePrice the product's base price.
     * @param eta       the product's delivery time, in days.
     * @param country   the country the product comes from.
     * @param tax       the customs tax, as a percentage.
     * @return the new product's identifier.
     * @throws InvalidRegistrationException if the data is invalid.
     */
    public int registerImportedProduct(String name, String category, int basePrice, int eta,
            String country, double tax) throws InvalidRegistrationException {
        return _erp.registerImportedProduct(name, category, basePrice, eta, country, tax).getId();
    }

    /**
     * @param id      the product's identifier.
     * @param visitor the visitor that produces the description.
     * @return the product's description.
     * @throws UnknownProductException if there is no such product.
     */
    public String showProduct(int id, EntityVisitor visitor) throws UnknownProductException {
        return _erp.showProduct(id, visitor);
    }

    /**
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of all products.
     */
    public List<String> showProducts(EntityVisitor visitor) {
        return _erp.showProducts(visitor);
    }

    /** @return the names of the product types that can be registered. */
    public List<String> getProductTypes() {
        return _erp.getProductTypes();
    }

    /** @return the names of the product categories. */
    public List<String> getCategories() {
        return _erp.getCategories();
    }

    /** @return the names of the search criteria. */
    public List<String> getSearchCriteria() {
        return _erp.getSearchCriteria();
    }

    /**
     * @param criterion the search criterion's name.
     * @param term      the search term.
     * @param visitor   the visitor that produces the descriptions.
     * @return the descriptions of the products that match.
     */
    public List<String> search(String criterion, String term, EntityVisitor visitor) {
        return _erp.search(criterion, term, visitor);
    }

    // --- supplies ----------------------------------------------------------

    /**
     * @param companyId the company's identifier.
     * @param productId the product's identifier.
     * @param amount    the units to add (negative to remove).
     * @param factor    the new price factor.
     * @return whether the inventory was changed.
     * @throws UnknownCompanyException if there is no such company.
     * @throws UnknownProductException if there is no such product.
     */
    public boolean changeInventory(int companyId, int productId, int amount, double factor)
            throws UnknownCompanyException, UnknownProductException {
        return _erp.changeInventory(companyId, productId, amount, factor);
    }

    /**
     * @param companyId the company's identifier.
     * @param visitor   the visitor that produces the descriptions.
     * @return the descriptions of the company's supplies.
     * @throws UnknownCompanyException if there is no such company.
     */
    public List<String> showCompanyProducts(int companyId, EntityVisitor visitor) throws UnknownCompanyException {
        return _erp.showCompanyProducts(companyId, visitor);
    }

    // --- baskets -----------------------------------------------------------

    /**
     * @param email     the client's e-mail address.
     * @param companyId the company's identifier.
     * @return the client's basket at that company.
     * @throws UnknownClientException  if there is no such client.
     * @throws UnknownCompanyException if there is no such company.
     */
    public Basket getBasket(String email, int companyId) throws UnknownClientException, UnknownCompanyException {
        return _erp.getBasket(email, companyId);
    }

    /**
     * @param basket    the basket.
     * @param productId the product's identifier.
     * @param amount    the units to add (negative to remove).
     * @return what happened to the product's line.
     * @throws UnknownProductException    if there is no such product.
     * @throws UnsuppliedProductException if the basket's company does not
     *                                    supply the product.
     */
    public ChangeResult changeProduct(Basket basket, int productId, int amount)
            throws UnknownProductException, UnsuppliedProductException {
        return _erp.changeProduct(basket, productId, amount);
    }

    /**
     * @param basket  the basket.
     * @param visitor the visitor that produces the description.
     * @return the basket's description.
     */
    public String showBasket(Basket basket, EntityVisitor visitor) {
        return _erp.showBasket(basket, visitor);
    }

    /** @return the names of the split strategies. */
    public List<String> getSplitStrategies() {
        return _erp.getSplitStrategies();
    }

    /**
     * @param basket the basket.
     * @param name   the split strategy's name.
     */
    public void setSplitStrategy(Basket basket, String name) {
        _erp.setSplitStrategy(basket, name);
    }

    /** @return the names of the transport modalities. */
    public List<String> getModalities() {
        return _erp.getModalities();
    }

    /**
     * @param basket the basket.
     * @param name   the transport modality's name.
     */
    public void setModality(Basket basket, String name) {
        _erp.setModality(basket, name);
    }

    /** @return the keys of the additional services. */
    public List<String> getAdditionalServices() {
        return _erp.getAdditionalServices();
    }

    /**
     * @param basket the basket.
     * @param name   the additional service's key.
     */
    public void addService(Basket basket, String name) {
        _erp.addService(basket, name);
    }

    // --- purchases ---------------------------------------------------------

    /**
     * Turns a basket into a purchase.
     *
     * @param basket  the basket.
     * @param visitor the visitor that produces the description.
     * @return the new purchase's description.
     * @throws InsufficientInventoryException if the company lacks units of a
     *                                        product (nothing is changed).
     */
    public String checkout(Basket basket, EntityVisitor visitor) throws InsufficientInventoryException {
        return _erp.checkout(basket).accept(visitor);
    }

    /**
     * @param id      the purchase's identifier.
     * @param visitor the visitor that produces the description.
     * @return the purchase's description.
     * @throws UnknownPurchaseException if there is no such purchase.
     */
    public String showPurchase(int id, EntityVisitor visitor) throws UnknownPurchaseException {
        return _erp.showPurchase(id, visitor);
    }

    /**
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of all purchases.
     */
    public List<String> showPurchases(EntityVisitor visitor) {
        return _erp.showPurchases(visitor);
    }
}
