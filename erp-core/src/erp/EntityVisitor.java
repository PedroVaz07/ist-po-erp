package erp;

/** Visitor over the domain entities, producing their textual description. */
public interface EntityVisitor {
    String visitCompany(Company company);

    String visitClient(Client client);

    String visitNationalProduct(NationalProduct product);

    String visitImportedProduct(ImportedProduct product);

    String visitSupply(Supply supply);
}