package erp.app;

import erp.purchase.Purchase;

/** Produces the one-line summary of a purchase, without its orders. */
public class PurchaseSummaryVisitor extends TextVisitor {

    @Override
    public String visitPurchase(Purchase purchase) {
        return purchaseHeader(purchase);
    }
}
