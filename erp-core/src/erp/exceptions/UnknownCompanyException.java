package erp.exceptions;

/** Thrown when no company is registered with the given identifier. */

public class UnknownCompanyException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202607021200L;

    private final int _companyId;

    public UnknownCompanyException(int companyId) {
        _companyId = companyId;
    }

    public int getId() {
        return _companyId;
    }
}