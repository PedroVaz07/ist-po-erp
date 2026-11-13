package erp;

import erp.exceptions.*;
import java.io.*;
//FIXME maybe import classes
import java.util.ArrayList;
import java.util.List;

import javax.naming.InvalidNameException;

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

    // FIXME maybe define constructors

    // --- persistence -------------------------------------------------------

    public void save() throws MissingFileAssociationException, IOException {
        // FIXME implement method
    }

    public void saveAs(String filename) throws MissingFileAssociationException, IOException {
        // FIXME implement method
    }

    public void load(String filename) throws UnavailableFileException {
        // FIXME implement method
    }

    public void advanceDate(int days) {
        _erp.advanceDate(days);
    }

    public int currentDate() {
        return _erp.currentDate();
    }

    public int registerCompany(String name) throws InvalidRegistrationException {
        return _erp.registerCompany(name).getId();
    }

    public String showCompany(int id, EntityVisitor visitor) throws UnknownCompanyException {
        return _erp.showCompany(id, visitor);
    }

    public List<String> showCompanies(EntityVisitor visitor) {
        return _erp.showCompanies(visitor);
    }

    public void importFile(String filename) throws ImportFileException {
        try {
            if (filename != null && !filename.isEmpty())
                _erp.importFile(filename);
        } catch (IOException | UnrecognizedEntryException | InvalidRegistrationException e) {
            throw new ImportFileException(filename, e);
        }
    }

    // FIXME implement other methods

}
