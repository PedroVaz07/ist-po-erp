package erp.app;

import erp.Company;

import java.util.Locale;

import erp.Client;
import erp.EntityVisitor;

/** Produces the textual format of each entity required by the application. */
public class TextVisitor implements EntityVisitor {

    @Override
    public String visitCompany(Company company) {
        return company.getId() + " - " + company.getName();
    }

    @Override
    public String visitClient(Client client) {
        return client.getEmail() + " - " + client.getName() + " - "
                + String.format(Locale.US, "%.2f", client.getTotalSpent());
    }
}