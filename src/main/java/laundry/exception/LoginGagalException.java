package laundry.exception;

/** Username atau password salah. */
public class LoginGagalException extends LaundryException {

    public LoginGagalException() {
        super("Username atau password salah.");
    }
}
