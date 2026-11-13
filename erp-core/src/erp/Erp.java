package erp;

import java.util.ArrayList;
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
    private int _contId = 1;
    private int _day = 1;
    private Map<Integer, Company> _companyMap = new TreeMap<>();

    // FIXME maybe implement constructor

    public void advanceDate(int days) {
        if (days > 0) {
            _day = _day + days;
        }
    }

    public int currentDate() {
        return _day;
    }

    public Company registerCompany(String name) throws InvalidRegistrationException {
        if (name.isBlank()) {
            throw new InvalidRegistrationException();
        }
        Company company = new Company(_contId, name);
        _companyMap.put(company.getId(), company);
        _contId++;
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

    // --- text file import --------------------------------------------------
    private void process(String[] fields) throws InvalidRegistrationException {
        switch (fields[0]) {
            case "COMPANY":
                registerCompany(fields[1]);
                break;

            default:
                break;
        }
    }

    void importFile(String filename) throws UnrecognizedEntryException, IOException, InvalidRegistrationException {
        try (var reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                var fields = line.split(":");
                process(fields);
            }
        }
    }

}
