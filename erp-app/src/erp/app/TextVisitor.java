package erp.app;

import erp.Company;

import java.util.Locale;

import erp.Client;
import erp.EntityVisitor;
import erp.ImportedProduct;
import erp.NationalProduct;
import erp.Product;
import erp.Supply;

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

    @Override
    public String visitNationalProduct(NationalProduct product) {
        return productFields(product, "NACIONAL");
    }

    @Override
    public String visitImportedProduct(ImportedProduct product) {
        return productFields(product, "IMPORTADO") + " - " + product.getCountry() + " - " + product.getTax();
    }

    private String productFields(Product product, String type) {
        return product.getId() + " - " + type + " - " + product.getName() + " - " + product.getCategory()
                + " - " + money(product.getBasePrice()) + " - " + money(product.recommendedPrice())
                + " - " + product.getEta() + " - " + product.totalUnits();
    }

    private String money(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    @Override
    public String visitSupply(Supply supply) {
        return supply.getCompany().getId() + " - " + supply.getProduct().getId() + " - " + supply.getUnits() + " - "
                + supply.getFactor() + " - " + money(supply.sellingPrice());
    }
}