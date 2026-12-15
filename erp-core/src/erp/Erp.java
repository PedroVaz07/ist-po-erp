package erp;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import erp.basket.AdditionalService;
import erp.basket.Basket;
import erp.basket.ByDeadline;
import erp.basket.ChangeOutcome;
import erp.basket.ChangeResult;
import erp.basket.GiftCard;
import erp.basket.SingleOrder;
import erp.basket.SplitStrategy;
import erp.basket.Wrap;
import erp.exceptions.InsufficientInventoryException;
import erp.exceptions.InvalidRegistrationException;
import erp.exceptions.UnknownClientException;
import erp.exceptions.UnknownCompanyException;
import erp.exceptions.UnknownProductException;
import erp.exceptions.UnknownPurchaseException;
import erp.exceptions.UnrecognizedEntryException;
import erp.exceptions.UnsuppliedProductException;
import erp.notification.Notification;
import erp.purchase.Purchase;

/**
 * The whole ERP system: holds all the state and the domain logic.
 *
 * <p>
 * It keeps the registries of companies, clients, products and transport
 * modalities, the search criteria and the current date. Every operation
 * requested by the application arrives here through the {@link ErpManager}
 * façade. Textual descriptions of the entities are produced by an
 * {@link EntityVisitor} supplied by the caller, so this class knows nothing
 * about presentation formats.
 * </p>
 */
class Erp implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    /** The current date of the system (in days). */
    private int _day = 1;

    /** Whether the state changed since it was last saved or loaded. */
    private boolean _changed = false;

    /** All companies, by identifier. */
    private final Map<Integer, Company> _companies = new TreeMap<>();

    /** The identifier to give to the next company. */
    private int _nextCompanyId = 1;

    /** All clients, by e-mail (compared regardless of case). */
    private final Map<String, Client> _clients = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    /** All products, national or imported, by identifier. */
    private final Map<Integer, Product> _products = new TreeMap<>();

    /** The identifier to give to the next product. */
    private int _nextProductId = 1;

    /** All purchases, by identifier. */
    private final Map<Integer, Purchase> _purchases = new TreeMap<>();

    /** The identifier to give to the next purchase. */
    private int _nextPurchaseId = 1;

    /** The available product search criteria, by name. */
    private final Map<String, SearchCriterion> _criteria = new TreeMap<>();

    /** The transport modalities, by name. */
    private final Map<String, TransportModality> _modalities = new TreeMap<>();

    /** The strategies for splitting a purchase into orders, by name. */
    private final Map<String, SplitStrategy> _splitStrategies = new TreeMap<>();

    /**
     * A model of each additional service, by key (see
     * {@link AdditionalService#wrap}).
     */
    private final Map<String, AdditionalService> _additionalServices = new TreeMap<>();

    /**
     * Creates an empty system, offering the initial search criteria, split
     * strategies and additional services. A new criterion, strategy or service
     * only needs one more entry here.
     */
    Erp() {
        _criteria.put("NOME", new ByName());
        _criteria.put("CATEGORIA", new ByCategory());
        _criteria.put("ORIGEM", new ByOrigin());

        _splitStrategies.put("UNICA", new SingleOrder());
        _splitStrategies.put("PRAZO", new ByDeadline());

        _additionalServices.put("EMBRULHO", new Wrap(null));
        _additionalServices.put("CARTAO_OFERTA", new GiftCard(null));
    }

    // --- date --------------------------------------------------------------

    /**
     * Advances the current date, one day at a time, telling every purchase about
     * each new day. Non-positive values have no effect.
     *
     * @param days the number of days to advance.
     */
    public void advanceDate(int days) {
        for (int i = 0; i < days; i++) {
            _day++;
            for (Purchase purchase : _purchases.values()) {
                purchase.dayChanged(_day);
            }
            _changed = true;
        }
    }

    /**
     * @return the current date.
     */
    public int currentDate() {
        return _day;
    }

    // --- changes -----------------------------------------------------------

    /**
     * @return true if the state changed since it was last saved or loaded.
     */
    public boolean hasChanges() {
        return _changed;
    }

    /** Records that the current state has been saved (or has just been loaded). */
    public void markSaved() {
        _changed = false;
    }

    // --- companies ---------------------------------------------------------

    /**
     * Registers a company, giving it the next company identifier.
     *
     * @param name the company's name.
     * @return the new company.
     * @throws InvalidRegistrationException if the name is empty.
     */
    public Company registerCompany(String name) throws InvalidRegistrationException {
        if (name.isBlank()) {
            throw new InvalidRegistrationException();
        }
        Company company = new Company(_nextCompanyId++, name);
        _companies.put(company.getId(), company);
        _changed = true;
        return company;
    }

    /**
     * Describes one company.
     *
     * @param id      the company's identifier.
     * @param visitor the visitor that produces the description.
     * @return the company's description.
     * @throws UnknownCompanyException if there is no company with that identifier.
     */
    public String showCompany(int id, EntityVisitor visitor) throws UnknownCompanyException {
        return findCompany(id).accept(visitor);
    }

    /**
     * Describes every company, ordered by identifier.
     *
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of all companies.
     */
    public List<String> showCompanies(EntityVisitor visitor) {
        List<String> result = new ArrayList<>();
        for (Company company : _companies.values()) {
            result.add(company.accept(visitor));
        }
        return result;
    }

    // --- clients -----------------------------------------------------------

    /**
     * Registers a client, identified by its e-mail address.
     *
     * @param name  the client's name.
     * @param email the client's e-mail address (its identifier).
     * @return the new client.
     * @throws InvalidRegistrationException if a field is empty or the e-mail is
     *                                      already in use (regardless of case).
     */
    public Client registerClient(String name, String email) throws InvalidRegistrationException {
        if (name.isBlank() || email.isBlank() || _clients.containsKey(email)) {
            throw new InvalidRegistrationException();
        }
        Client client = new Client(email, name);
        _clients.put(client.getEmail(), client);
        _changed = true;
        return client;
    }

    /**
     * Describes one client.
     *
     * @param email   the client's e-mail address (regardless of case).
     * @param visitor the visitor that produces the description.
     * @return the client's description.
     * @throws UnknownClientException if there is no client with that e-mail.
     */
    public String showClient(String email, EntityVisitor visitor) throws UnknownClientException {
        return findClient(email).accept(visitor);
    }

    /**
     * Describes every client, ordered by name and then by e-mail (both
     * regardless of case).
     *
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of all clients.
     */
    public List<String> showClients(EntityVisitor visitor) {
        List<Client> clients = new ArrayList<>(_clients.values());
        clients.sort(Comparator.comparing(Client::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Client::getEmail, String.CASE_INSENSITIVE_ORDER));
        List<String> result = new ArrayList<>();
        for (Client client : clients) {
            result.add(client.accept(visitor));
        }
        return result;
    }

    /**
     * Describes the notifications a client has not yet seen, in the order they
     * were sent, and forgets them.
     *
     * @param email   the client's e-mail address (regardless of case).
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of the notifications (empty if there are none).
     * @throws UnknownClientException if there is no client with that e-mail.
     */
    public List<String> showClientNotifications(String email, EntityVisitor visitor)
            throws UnknownClientException {
        List<String> result = new ArrayList<>();
        for (Notification notification : findClient(email).collectNotifications()) {
            result.add(notification.accept(visitor));
        }
        if (!result.isEmpty()) {
            _changed = true;
        }
        return result;
    }

    /**
     * Gets a client's basket at a company, creating it empty if it does not exist
     * yet.
     *
     * @param email     the client's identifier.
     * @param companyId the company's identifier.
     * @return the client's basket at that company.
     * @throws UnknownClientException  if there is no client with that e-mail.
     * @throws UnknownCompanyException if there is no company with that identifier.
     */
    public Basket getBasket(String email, int companyId) throws UnknownClientException, UnknownCompanyException {
        Client client = findClient(email);
        return client.getBasket(findCompany(companyId));
    }

    // --- products ----------------------------------------------------------

    /**
     * Registers a national product, giving it the next product identifier.
     *
     * @param name      the product's name.
     * @param category  the product's category (one of {@link #getCategories()}).
     * @param basePrice the base price (positive).
     * @param eta       the base delivery time, in days (not negative).
     * @return the new product.
     * @throws InvalidRegistrationException if some value is invalid.
     */
    public NationalProduct registerNationalProduct(String name, String category, int basePrice, int eta)
            throws InvalidRegistrationException {
        validateProduct(name, basePrice, eta);
        NationalProduct product = new NationalProduct(_nextProductId++, name, Category.valueOf(category),
                basePrice, eta);
        addProduct(product);
        return product;
    }

    /**
     * Registers an imported product, giving it the next product identifier.
     *
     * @param name      the product's name.
     * @param category  the product's category (one of {@link #getCategories()}).
     * @param basePrice the base price (positive).
     * @param eta       the base delivery time, in days (not negative).
     * @param country   the country of origin.
     * @param tax       the customs tax, as a percentage (not negative).
     * @return the new product.
     * @throws InvalidRegistrationException if some value is invalid.
     */
    public ImportedProduct registerImportedProduct(String name, String category, int basePrice, int eta,
            String country, double tax) throws InvalidRegistrationException {
        validateProduct(name, basePrice, eta);
        if (country.isBlank() || tax < 0) {
            throw new InvalidRegistrationException();
        }
        ImportedProduct product = new ImportedProduct(_nextProductId++, name, Category.valueOf(category),
                basePrice, eta, country, tax);
        addProduct(product);
        return product;
    }

    /**
     * Describes one product.
     *
     * @param id      the product's identifier.
     * @param visitor the visitor that produces the description.
     * @return the product's description.
     * @throws UnknownProductException if there is no product with that identifier.
     */
    public String showProduct(int id, EntityVisitor visitor) throws UnknownProductException {
        return findProduct(id).accept(visitor);
    }

    /**
     * Describes every product, ordered by identifier.
     *
     * @param visitor the visitor that produces the descriptions.
     * @return the descriptions of all products.
     */
    public List<String> showProducts(EntityVisitor visitor) {
        List<String> result = new ArrayList<>();
        for (Product product : _products.values()) {
            result.add(product.accept(visitor));
        }
        return result;
    }

    /**
     * @return the names of the product types that can be registered.
     */
    public List<String> getProductTypes() {
        return List.of("NACIONAL", "IMPORTADO");
    }

    /**
     * @return the names of the product categories.
     */
    public List<String> getCategories() {
        List<String> result = new ArrayList<>();
        for (Category category : Category.values()) {
            result.add(category.name());
        }
        return result;
    }

    // --- supplies ----------------------------------------------------------

    /**
     * Changes the inventory of a product at a company: the amount is added to the
     * units the company holds and the factor replaces the previous one. If the
     * company did not supply the product yet, it starts doing so (which requires a
     * positive amount). Invalid changes have no effect.
     *
     * @param companyId the company's identifier.
     * @param productId the product's identifier.
     * @param amount    the number of units to add (may be negative).
     * @param factor    the new price factor (must be positive).
     * @return true if the inventory was changed; false if the change was invalid.
     * @throws UnknownCompanyException if there is no company with that identifier.
     * @throws UnknownProductException if there is no product with that identifier.
     */
    public boolean changeInventory(int companyId, int productId, int amount, double factor)
            throws UnknownCompanyException, UnknownProductException {
        Company company = findCompany(companyId);
        Product product = findProduct(productId);
        if (factor <= 0) {
            return false;
        }

        Supply supply = company.getSupply(productId);
        if (supply == null) {
            if (amount <= 0) {
                return false;
            }
            supply = new Supply(company, product, amount, factor);
            company.addSupply(supply);
            product.addSupply(supply);
        } else {
            if (supply.getUnits() + amount < 0) {
                return false;
            }
            supply.change(amount, factor);
        }
        _changed = true;
        return true;
    }

    /**
     * Describes the products a company currently makes available (those with
     * units in stock), ordered by product identifier.
     *
     * @param companyId the company's identifier.
     * @param visitor   the visitor that produces the descriptions.
     * @return the descriptions of the company's supplies.
     * @throws UnknownCompanyException if there is no company with that identifier.
     */
    public List<String> showCompanyProducts(int companyId, EntityVisitor visitor) throws UnknownCompanyException {
        List<String> result = new ArrayList<>();
        for (Supply supply : findCompany(companyId).getSupplies()) {
            if (supply.getUnits() > 0) {
                result.add(supply.accept(visitor));
            }
        }
        return result;
    }

    /**
     * Describes the clients who bought from a company, ordered by e-mail.
     *
     * @param companyId the company's identifier.
     * @param visitor   the visitor that produces the descriptions.
     * @return the clients' descriptions.
     * @throws UnknownCompanyException if there is no company with that identifier.
     */
    public List<String> showCompanyClients(int companyId, EntityVisitor visitor) throws UnknownCompanyException {
        List<String> result = new ArrayList<>();
        for (Client client : findCompany(companyId).getClients()) {
            result.add(client.accept(visitor));
        }
        return result;
    }

    // --- search ------------------------------------------------------------

    /**
     * @return the names of the available search criteria.
     */
    public List<String> getSearchCriteria() {
        return new ArrayList<>(_criteria.keySet());
    }

    /**
     * Describes the products matching a term according to a criterion, ordered
     * by identifier.
     *
     * @param criterion the criterion's name (one of {@link #getSearchCriteria()}).
     * @param term      the term to compare with (complete value, regardless of
     *                  case).
     * @param visitor   the visitor that produces the descriptions.
     * @return the descriptions of the matching products (possibly none).
     */
    public List<String> search(String criterion, String term, EntityVisitor visitor) {
        SearchCriterion searchCriterion = _criteria.get(criterion);
        List<String> result = new ArrayList<>();
        for (Product product : _products.values()) {
            if (searchCriterion.matches(product, term)) {
                result.add(product.accept(visitor));
            }
        }
        return result;
    }

    // --- baskets -----------------------------------------------------------

    /**
     * Changes the units of a product in a basket: a positive amount adds units,
     * a negative one removes them, and a line left with no units leaves the
     * basket. The application state is marked as changed only when the basket
     * actually changes.
     *
     * @param basket    the basket to change.
     * @param productId the product's identifier.
     * @param amount    the number of units to add (negative to remove).
     * @return the outcome of the change and the units the line was left with.
     * @throws UnknownProductException    if there is no product with that
     *                                    identifier.
     * @throws UnsuppliedProductException if the basket's company does not supply
     *                                    the product.
     */
    public ChangeResult changeProduct(Basket basket, int productId, int amount)
            throws UnknownProductException, UnsuppliedProductException {
        ChangeResult result = basket.change(findProduct(productId), amount);
        if (result.getOutcome() == ChangeOutcome.CHANGED || result.getOutcome() == ChangeOutcome.REMOVED) {
            _changed = true;
        }
        return result;
    }

    /**
     * Describes a basket: its summary followed by its lines, priced at the
     * company's current selling prices.
     *
     * @param basket  the basket to describe.
     * @param visitor the visitor that produces the description.
     * @return the basket's description.
     */
    public String showBasket(Basket basket, EntityVisitor visitor) {
        return basket.accept(visitor);
    }

    /**
     * Gets the names of the available strategies for splitting a purchase into
     * orders.
     *
     * @return the strategies' names (e.g., UNICA, PRAZO).
     */
    public List<String> getSplitStrategies() {
        return new ArrayList<>(_splitStrategies.keySet());
    }

    /**
     * Chooses how a basket's purchase will be split into orders.
     *
     * @param basket the basket to change.
     * @param name   the strategy's name (one of {@link #getSplitStrategies()}).
     */
    public void setSplitStrategy(Basket basket, String name) {
        SplitStrategy strategy = _splitStrategies.get(name);
        basket.setSplitStrategy(strategy);
        _changed = true;
    }

    /**
     * Chooses the transport modality of a basket's purchase.
     *
     * @param basket the basket to change.
     * @param name   the modality's name (one of {@link #getModalities()}).
     */
    public void setModality(Basket basket, String name) {
        TransportModality modality = _modalities.get(name);
        basket.setModality(modality);
        _changed = true;
    }

    /**
     * Gets the names of the additional services a purchase may include.
     *
     * @return the services' keys (e.g., CARTAO_OFERTA, EMBRULHO).
     */
    public List<String> getAdditionalServices() {
        return new ArrayList<>(_additionalServices.keySet());
    }

    /**
     * Adds a service to a basket's purchase. The same service may be added more
     * than once.
     *
     * @param basket the basket to change.
     * @param name   the service's key (one of {@link #getAdditionalServices()}).
     */
    public void addService(Basket basket, String name) {
        AdditionalService service = _additionalServices.get(name);
        basket.addService(service);
        _changed = true;
    }

    // --- purchases ---------------------------------------------------------

    /**
     * Turns a basket into a purchase, made today and given the next purchase
     * identifier. The client is charged and the company starts following the
     * client. Nothing changes if the company lacks units of some product.
     *
     * @param basket the basket to finalize.
     * @return the new purchase.
     * @throws InsufficientInventoryException if the company does not have enough
     *                                        units of some product.
     */
    public Purchase checkout(Basket basket) throws InsufficientInventoryException {
        Purchase purchase = basket.checkout(_nextPurchaseId, _day);
        _nextPurchaseId++;
        _purchases.put(purchase.getId(), purchase);
        purchase.getClient().addSpending(purchase.totalCost());
        purchase.getCompany().follow(purchase.getClient());
        _changed = true;
        return purchase;
    }

    /**
     * Describes one purchase, with its orders.
     *
     * @param id      the purchase's identifier.
     * @param visitor the visitor that produces the description.
     * @return the purchase's description.
     * @throws UnknownPurchaseException if there is no purchase with that
     *                                  identifier.
     */
    public String showPurchase(int id, EntityVisitor visitor) throws UnknownPurchaseException {
        Purchase purchase = _purchases.get(id);
        if (purchase == null) {
            throw new UnknownPurchaseException(id);
        }
        return purchase.accept(visitor);
    }

    /**
     * Describes all purchases, ordered by identifier.
     *
     * @param visitor the visitor that produces the descriptions.
     * @return the purchases' descriptions.
     */
    public List<String> showPurchases(EntityVisitor visitor) {
        List<String> result = new ArrayList<>();
        for (Purchase purchase : _purchases.values()) {
            result.add(purchase.accept(visitor));
        }
        return result;
    }

    // --- transport modalities ----------------------------------------------

    /**
     * Gets the names of the transport modalities defined so far.
     *
     * @return the modalities' names (e.g., EXPRESSO, NORMAL).
     */
    public List<String> getModalities() {
        return new ArrayList<>(_modalities.keySet());
    }

    /**
     * Registers a transport modality, with its tariff and transport time.
     *
     * @param name   the modality's name (e.g., EXPRESSO).
     * @param tariff the transport tariff.
     * @param time   the transport time, in days.
     */
    public void registerModality(String name, int tariff, int time) {
        TransportModality modality = new TransportModality(name, tariff, time);
        _modalities.put(modality.getName(), modality);
        _changed = true;
    }

    // --- text file import --------------------------------------------------

    /**
     * Reads a text file, registering each entity it describes, one per line.
     *
     * @param filename the name of the file to read.
     * @throws IOException                  if the file cannot be read.
     * @throws UnrecognizedEntryException   if a line has an unknown type.
     * @throws InvalidRegistrationException if an entity cannot be registered.
     * @throws UnknownCompanyException      if a supply refers to an unknown
     *                                      company.
     * @throws UnknownProductException      if a supply refers to an unknown
     *                                      product.
     */
    void importFile(String filename) throws IOException, UnrecognizedEntryException,
            InvalidRegistrationException, UnknownCompanyException, UnknownProductException {
        try (var reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    importEntry(line.split(":"));
                }
            }
        }
    }

    /**
     * Registers the entity described by one line of an import file.
     *
     * @param fields the line, split into its fields (the first is the type).
     * @throws UnrecognizedEntryException   if the type is unknown.
     * @throws InvalidRegistrationException if the entity cannot be registered.
     * @throws UnknownCompanyException      if a supply names an unknown company.
     * @throws UnknownProductException      if a supply names an unknown product.
     */
    private void importEntry(String[] fields) throws UnrecognizedEntryException,
            InvalidRegistrationException, UnknownCompanyException, UnknownProductException {
        switch (fields[0]) {
            case "COMPANY" -> registerCompany(fields[1]);
            case "CLIENT" -> registerClient(fields[1], fields[2]);
            case "NATIONAL" -> registerNationalProduct(fields[1], fields[3], Integer.parseInt(fields[2]),
                    Integer.parseInt(fields[4]));
            case "IMPORTED" -> registerImportedProduct(fields[1], fields[3], Integer.parseInt(fields[2]),
                    Integer.parseInt(fields[4]), fields[5], Double.parseDouble(fields[6]));
            case "SUPPLY" -> changeInventory(Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                    Integer.parseInt(fields[3]), Double.parseDouble(fields[4]));
            case "RATE" -> registerModality(fields[1], Integer.parseInt(fields[2]), Integer.parseInt(fields[3]));
            default -> throw new UnrecognizedEntryException(String.join(":", fields));
        }
    }

    // --- auxiliary lookups -------------------------------------------------

    /**
     * @param id the company's identifier.
     * @return the company with that identifier.
     * @throws UnknownCompanyException if there is none.
     */
    private Company findCompany(int id) throws UnknownCompanyException {
        Company company = _companies.get(id);
        if (company == null) {
            throw new UnknownCompanyException(id);
        }
        return company;
    }

    /**
     * @param email the client's e-mail address (regardless of case).
     * @return the client with that e-mail.
     * @throws UnknownClientException if there is none.
     */
    private Client findClient(String email) throws UnknownClientException {
        Client client = _clients.get(email);
        if (client == null) {
            throw new UnknownClientException(email);
        }
        return client;
    }

    /**
     * @param id the product's identifier.
     * @return the product with that identifier.
     * @throws UnknownProductException if there is none.
     */
    private Product findProduct(int id) throws UnknownProductException {
        Product product = _products.get(id);
        if (product == null) {
            throw new UnknownProductException(id);
        }
        return product;
    }

    /**
     * Checks the values common to every product type.
     *
     * @param name      the product's name.
     * @param basePrice the product's base price.
     * @param eta       the product's delivery time, in days.
     * @throws InvalidRegistrationException if the name is empty, the base price is
     *                                      not positive or the delivery time is
     *                                      negative.
     */
    private void validateProduct(String name, int basePrice, int eta) throws InvalidRegistrationException {
        if (name.isBlank() || basePrice <= 0 || eta < 0) {
            throw new InvalidRegistrationException();
        }
    }

    /**
     * Adds a newly created product to the registry.
     *
     * @param product the new product.
     */
    private void addProduct(Product product) {
        _products.put(product.getId(), product);
        _changed = true;
    }

}
