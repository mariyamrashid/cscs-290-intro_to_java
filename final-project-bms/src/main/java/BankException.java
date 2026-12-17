// Exceptions: base class for all the banking errors we expect
public class BankException extends Exception {

    public BankException(String message) {
        super(message);
    }
}
