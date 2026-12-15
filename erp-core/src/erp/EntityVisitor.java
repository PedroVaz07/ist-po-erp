package erp;

import erp.basket.Basket;
import erp.notification.Notification;
import erp.purchase.Purchase;

/**
 * Visitor over the domain entities, producing their textual description
 * (Visitor pattern). The core only offers the entities; how they are shown is
 * decided by the implementations, in the application.
 */
public interface EntityVisitor {

    /**
     * @param company the company to describe.
     * @return the company's description.
     */
    String visitCompany(Company company);

    /**
     * @param client the client to describe.
     * @return the client's description.
     */
    String visitClient(Client client);

    /**
     * @param product the national product to describe.
     * @return the product's description.
     */
    String visitNationalProduct(NationalProduct product);

    /**
     * @param product the imported product to describe.
     * @return the product's description.
     */
    String visitImportedProduct(ImportedProduct product);

    /**
     * @param supply the supply to describe.
     * @return the supply's description.
     */
    String visitSupply(Supply supply);

    /**
     * @param basket the basket to describe.
     * @return the basket's description.
     */
    String visitBasket(Basket basket);

    /**
     * @param purchase the purchase to describe.
     * @return the purchase's description.
     */
    String visitPurchase(Purchase purchase);

    /**
     * @param notification the notification to describe.
     * @return the notification's description.
     */
    String visitNotification(Notification notification);
}
