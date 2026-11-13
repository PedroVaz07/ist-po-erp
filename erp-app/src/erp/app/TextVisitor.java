package erp.app;

import erp.Company;
import erp.EntityVisitor;

/** Produces the textual format of each entity required by the application. */
public class TextVisitor implements EntityVisitor {

    @Override
    public String visitCompany(Company company) {
        return company.getId() + " - " + company.getName();
    }
}