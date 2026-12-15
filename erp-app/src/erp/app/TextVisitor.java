package erp.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import erp.Client;
import erp.Company;
import erp.EntityVisitor;
import erp.ImportedProduct;
import erp.NationalProduct;
import erp.Product;
import erp.Supply;
import erp.basket.Basket;
import erp.basket.BasketLine;
import erp.notification.Notification;
import erp.purchase.Order;
import erp.purchase.Purchase;
import erp.purchase.PurchaseLine;

/** Produces the textual format of each entity required by the application. */
public class TextVisitor implements EntityVisitor {

    @Override
    public String visitCompany(Company company) {
        return company.getId() + " - " + company.getName();
    }

    @Override
    public String visitClient(Client client) {
        return client.getEmail() + " - " + client.getName() + " - " + money(client.getTotalSpent());
    }

    @Override
    public String visitNationalProduct(NationalProduct product) {
        return productFields(product, "NACIONAL");
    }

    @Override
    public String visitImportedProduct(ImportedProduct product) {
        return productFields(product, "IMPORTADO") + " - " + product.getCountry() + " - " + product.getTax();
    }

    /**
     * @param product a product.
     * @param type    the product's type, as shown (NACIONAL or IMPORTADO).
     * @return the fields common to every product type.
     */
    private String productFields(Product product, String type) {
        return product.getId() + " - " + type + " - " + product.getName() + " - " + product.getCategory()
                + " - " + money(product.getBasePrice()) + " - " + money(product.recommendedPrice())
                + " - " + product.getEta() + " - " + product.totalUnits();
    }

    /**
     * @param value an amount of money.
     * @return the amount with two decimal places.
     */
    String money(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    @Override
    public String visitSupply(Supply supply) {
        return supply.getCompany().getId() + " - " + supply.getProduct().getId() + " - " + supply.getUnits() + " - "
                + supply.getFactor() + " - " + money(supply.sellingPrice());
    }

    @Override
    public String visitBasket(Basket basket) {
        String text = basket.getClient().getEmail() + " - " + basket.getCompany().getId() + " - "
                + basket.getSplitStrategy().getName() + " - " + basket.transportDescription() + " - "
                + money(basket.totalCost());
        for (BasketLine line : basket.getLines()) {
            Product product = line.getProduct();
            text += "\n  " + product.getId() + " - " + product.getName() + " - " + line.getUnits() + " - "
                    + money(basket.getCompany().sellingPrice(product)) + " - " + money(basket.lineCost(line));
        }
        return text;
    }

    @Override
    public String visitPurchase(Purchase purchase) {
        String text = purchaseHeader(purchase);
        for (Order order : purchase.getOrders()) {
            text += "\n" + orderHeader(order);
            for (PurchaseLine line : order.getLines()) {
                Product product = line.getProduct();
                text += "\n  " + product.getId() + " - " + product.getName() + " - " + line.getAmount()
                        + " - " + money(line.getUnitPrice()) + " - " + money(line.cost());
            }
        }
        return text;
    }

    /**
     * @param purchase a purchase.
     * @return the purchase's summary line (without its orders).
     */
    String purchaseHeader(Purchase purchase) {
        return purchase.getId() + " - " + purchase.getClient().getEmail() + " - "
                + purchase.getCompany().getId() + " - " + purchase.getDate() + " - "
                + money(purchase.productsCost()) + " - " + money(purchase.ordersCost()) + " - "
                + money(purchase.totalCost());
    }

    /**
     * @param order an order.
     * @return the order's summary line: purchase, transport, delivery day and cost.
     */
    String orderHeader(Order order) {
        return order.getPurchaseId() + " - " + order.transportDescription() + " - "
                + order.deliveryDate() + " - " + money(order.cost());
    }

    @Override
    public String visitNotification(Notification notification) {
        Order order = notification.getOrder();
        List<String> ids = new ArrayList<>();
        for (PurchaseLine line : order.getLines()) {
            ids.add(String.valueOf(line.getProduct().getId()));
        }
        return notification.getSubject() + ": " + orderHeader(order) + " - " + String.join(",", ids);
    }
}
