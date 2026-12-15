package erp;

import java.io.Serializable;

/** A way of deciding whether a product matches a search term (Strategy pattern). */
public interface SearchCriterion extends Serializable {

    /**
     * @param product the product to check.
     * @param term    the search term.
     * @return whether the product matches the term.
     */
    boolean matches(Product product, String term);
}
