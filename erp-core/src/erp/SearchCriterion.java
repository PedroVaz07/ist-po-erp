package erp;

import java.io.Serializable;

public interface SearchCriterion extends Serializable {
    public boolean matches(Product product, String term);
}
