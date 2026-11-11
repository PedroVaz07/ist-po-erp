package erp;

import java.util.Map;
import java.util.TreeMap;
import erp.exceptions.*;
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

    public Company registerCompany(String name) {
        Company company = new Company(_contId, name);
        _companyMap.put(company.getId(), company);
        _contId++;
        return company;
    }

    // --- text file import --------------------------------------------------

    void importFile(String filename) throws UnrecognizedEntryException, IOException
    /* FIXME maybe other exceptions */ {
        // FIXME implement method
    }

}
