package erp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import erp.exceptions.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Serializable;
// FIXME maybe import classes

/** The whole ERP system: holds all the state and the domain logic. */
class Erp implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;
    // Company
    private int _contCompanyId = 1;
    private int _day = 1;
    private Map<Integer, Company> _companyMap = new TreeMap<>();
    // Client
    private Map<String, Client> _clientMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    // Product
    private Map<Integer, Product> _ProductMap = new TreeMap<>();
    private int _contProductId = 1;
    // SearchCriterion
    private Map<String, SearchCriterion> _criterionMap = new TreeMap<>();

    /** Whether the state changed since it was last saved or loaded. */
    private boolean _changed = false;

    Erp() {
        _criterionMap.put("NOME", new ByName());
        _criterionMap.put("CATEGORIA", new ByCategory());
        _criterionMap.put("ORIGEM", new ByOrigin());
    }

    public void advanceDate(int days) {
        if (days > 0) {
            _day = _day + days;
            _changed = true;
        }
    }

    public int currentDate() {
        return _day;
    }

    public boolean hasChanges() {
        return _changed;
    }

    public void markSaved() {
        _changed = false;
    }

    // COMPANY

    public Company registerCompany(String name) throws InvalidRegistrationException {
        if (name.isBlank()) {
            throw new InvalidRegistrationException();
        }
        Company company = new Company(_contCompanyId, name);
        _companyMap.put(company.getId(), company);
        _contCompanyId++;
        _changed = true;
        return company;
    }

    public String showCompany(int id, EntityVisitor visitor) throws UnknownCompanyException {
        Company company = _companyMap.get(id);
        if (company == null) {
            throw new UnknownCompanyException(id);
        }
        return company.accept(visitor);
    }

    public List<String> showCompanies(EntityVisitor visitor) {
        List<String> result = new ArrayList<>();
        for (Company c : _companyMap.values()) {
            result.add(c.accept(visitor));
        }
        return result;
    }

    // CLIENT

    public Client registerClient(String name, String email) throws InvalidRegistrationException {
        if (name.isBlank() || email.isBlank() || _clientMap.containsKey(email)) {
            throw new InvalidRegistrationException();
        }
        Client client = new Client(email, name);
        _clientMap.put(client.getEmail(), client);
        _changed = true;
        return client;
    }

    public String showClient(String email, EntityVisitor visitor) throws UnknownClientException {
        Client client = _clientMap.get(email);
        if (client == null) {
            throw new UnknownClientException(email);
        }
        return client.accept(visitor);
    }

    public List<String> showClients(EntityVisitor visitor) {
        List<Client> clients = new ArrayList<>(_clientMap.values());
        clients.sort(Comparator.comparing((Client c) -> c.getName(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(c -> c.getEmail(), String.CASE_INSENSITIVE_ORDER));
        List<String> result = new ArrayList<>();
        for (Client c : clients) {
            result.add(c.accept(visitor));
        }
        return result;
    }

    // Product

    public NationalProduct registerNationalProduct(String name, String category, int basePrice,
            int eta)
            throws InvalidRegistrationException {
        if (name.isBlank() || basePrice <= 0 || eta < 0) {
            throw new InvalidRegistrationException();
        }
        NationalProduct product = new NationalProduct(_contProductId, name, Category.valueOf(category),
                basePrice, eta);
        _ProductMap.put(product.getId(), product);
        _contProductId++;
        _changed = true;
        return product;
    }

    public ImportedProduct registerImportedProduct(String name, String category, int basePrice,
            int eta,
            String country,
            double tax) throws InvalidRegistrationException {
        if (name.isBlank() || basePrice <= 0 || eta < 0 || country.isBlank() || tax < 0) {
            throw new InvalidRegistrationException();
        }
        ImportedProduct product = new ImportedProduct(_contProductId, name, Category.valueOf(category),
                basePrice, eta,
                country,
                tax);
        _ProductMap.put(product.getId(), product);
        _contProductId++;
        _changed = true;
        return product;
    }

    public String showProduct(int id, EntityVisitor visitor) throws UnknownProductException {
        Product product = _ProductMap.get(id);
        if (product == null) {
            throw new UnknownProductException(id);
        }
        return product.accept(visitor);
    }

    public List<String> showProducts(EntityVisitor visitor) {
        List<String> result = new ArrayList<>();
        for (Product product : _ProductMap.values()) {
            result.add(product.accept(visitor));
        }
        return result;
    }

    public List<String> getProductTypes() {
        return List.of("NACIONAL", "IMPORTADO");
    }

    public List<String> getCategories() {
        List<String> result = new ArrayList<>();
        for (Category c : Category.values()) {
            result.add(c.name());
        }
        return result;
    }

    // Supply

    public boolean changeInventory(int companyId, int productId, int amount, double factor)
            throws UnknownCompanyException, UnknownProductException {
        Company company = _companyMap.get(companyId);
        if (company == null) {
            throw new UnknownCompanyException(companyId);
        }

        Product product = _ProductMap.get(productId);
        if (product == null) {
            throw new UnknownProductException(productId);
        }

        if (factor <= 0)
            return false;

        Supply supply = company.getSupply(productId);

        if (supply == null) {
            if (amount <= 0) {
                return false;
            }

            else {
                supply = new Supply(company, product, amount, factor);
                company.addSupply(supply);
                product.addSupply(supply);
            }
            _changed = true;
            return true;
        }

        if (supply.getUnits() + amount < 0)
            return false;

        supply.change(amount, factor);
        _changed = true;
        return true;
    }

    public List<String> getSearchCriteria() {
        return new ArrayList<>(_criterionMap.keySet());
    }

    public List<String> search(String criterion, String term, EntityVisitor visitor) {
        SearchCriterion searchCriterion = _criterionMap.get(criterion);
        List<String> result = new ArrayList<>();
        for (Product product : _ProductMap.values()) {
            if (searchCriterion.matches(product, term)) {
                result.add(product.accept(visitor));
            }
        }
        return result;
    }

    public List<String> showCompanyProducts(int companyId, EntityVisitor visitor) throws UnknownCompanyException {
        Company company = _companyMap.get(companyId);
        if (company == null) {
            throw new UnknownCompanyException(companyId);
        }

        List<String> result = new ArrayList<>();
        for (Supply s : company.getSupplies()) {
            if (s.getUnits() > 0)
                result.add(s.accept(visitor));
        }

        return result;
    }

    // --- text file import --------------------------------------------------
    private void process(String[] fields)
            throws InvalidRegistrationException, UnknownCompanyException, UnknownProductException {
        switch (fields[0]) {
            case "COMPANY":
                registerCompany(fields[1]);
                break;

            case "CLIENT":
                registerClient(fields[1], fields[2]);
                break;

            case "NATIONAL":
                registerNationalProduct(fields[1], fields[3], Integer.parseInt(fields[2]),
                        Integer.parseInt(fields[4]));
                break;

            case "IMPORTED":
                registerImportedProduct(fields[1], fields[3], Integer.parseInt(fields[2]),
                        Integer.parseInt(fields[4]), fields[5], Double.parseDouble(fields[6]));
                break;

            case "SUPPLY":
                changeInventory(Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                        Integer.parseInt(fields[3]), Double.parseDouble(fields[4]));
                break;

            default:
                break;
        }
    }

    void importFile(String filename) throws UnrecognizedEntryException, IOException, InvalidRegistrationException,
            UnknownCompanyException, UnknownProductException {
        try (var reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                var fields = line.split(":");
                process(fields);
            }
        }
    }

}
