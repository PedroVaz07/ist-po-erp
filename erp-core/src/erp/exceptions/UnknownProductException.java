package erp.exceptions;

public class UnknownProductException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202615112351L;

    private final int _id;

    public UnknownProductException(int id) {
        _id = id;
    }

    public int getId() {
        return _id;
    }

}