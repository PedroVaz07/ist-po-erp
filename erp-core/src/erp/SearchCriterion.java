package erp;

import java.io.Serializable;

/** A way of deciding whether a product matches a search term (Strategy pattern). */
public interface SearchCriterion extends Serializable {
    public boolean matches(Product product, String term);
}
