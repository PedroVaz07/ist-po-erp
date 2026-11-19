package erp;

import erp.basket.Basket;
import erp.exceptions.*;
import java.io.*;

import java.util.List;

/**
 * The façade of the ERP core: the single entry point through which the
 * application interacts with the domain.
 *
 * <p>
 * <b>Façade</b> pattern.
 * </p>
 */
public class ErpManager {

    /** The object doing all the actual work. */
    private Erp _erp = new Erp();
    /** The file associated with the current state, or null if none. */
    private String _filename = null;

    // --- persistence -------------------------------------------------------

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

    public void saveAs(String filename) throws MissingFileAssociationException, IOException {
        _filename = filename;
        save();
    }

    public void load(String filename) throws UnavailableFileException {
        try (var ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(filename)))) {
            _erp = (Erp) ois.readObject();
            _filename = filename;
            _erp.markSaved();
        } catch (IOException | ClassNotFoundException e) {
            throw new UnavailableFileException(filename);
        }
    }

    public boolean hasChanges() {
        return _erp.hasChanges();
    }

    public void advanceDate(int days) {
        _erp.advanceDate(days);
    }

    public int currentDate() {
        return _erp.currentDate();
    }

    // Company

    public int registerCompany(String name) throws InvalidRegistrationException {
        return _erp.registerCompany(name).getId();
    }

    public String showCompany(int id, EntityVisitor visitor) throws UnknownCompanyException {
        return _erp.showCompany(id, visitor);
    }

    public List<String> showCompanies(EntityVisitor visitor) {
        return _erp.showCompanies(visitor);
    }

    // Client

    public String registerClient(String name, String email) throws InvalidRegistrationException {
        return _erp.registerClient(name, email).getEmail();
    }

    public String showClient(String email, EntityVisitor visitor) throws UnknownClientException {
        return _erp.showClient(email, visitor);
    }

    public List<String> showClients(EntityVisitor visitor) {
        return _erp.showClients(visitor);
    }

    public Basket getBasket(String email, int companyId) throws UnknownClientException, UnknownCompanyException {
        return _erp.getBasket(email, companyId);
    }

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

    // Product

    public int registerNationalProduct(String name, String category, int basePrice, int eta)
            throws InvalidRegistrationException {
        return _erp.registerNationalProduct(name, category, basePrice, eta).getId();
    }

    public int registerImportedProduct(String name, String category, int basePrice, int eta,
            String country, double tax) throws InvalidRegistrationException {
        return _erp.registerImportedProduct(name, category, basePrice, eta, country, tax).getId();
    }

    public String showProduct(int id, EntityVisitor visitor) throws UnknownProductException {
        return _erp.showProduct(id, visitor);
    }

    public List<String> showProducts(EntityVisitor visitor) {
        return _erp.showProducts(visitor);
    }

    public List<String> getProductTypes() {
        return _erp.getProductTypes();
    }

    public List<String> getCategories() {
        return _erp.getCategories();
    }

    public List<String> getSearchCriteria() {
        return _erp.getSearchCriteria();
    }

    public List<String> search(String criterion, String term, EntityVisitor visitor) {
        return _erp.search(criterion, term, visitor);
    }

    // Supply

    public boolean changeInventory(int companyId, int productId, int amount, double factor)
            throws UnknownCompanyException, UnknownProductException {
        return _erp.changeInventory(companyId, productId, amount, factor);
    }

    public List<String> showCompanyProducts(int companyId, EntityVisitor visitor) throws UnknownCompanyException {
        return _erp.showCompanyProducts(companyId, visitor);
    }
}
