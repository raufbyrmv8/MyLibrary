package az.ingress.libraryms.exception;


import az.ingress.common.exception.AbstractException;
import az.ingress.common.exception.ApplicationException;

public class IllegalStateException extends ApplicationException {
    public IllegalStateException(AbstractException exceptions, Object... args) {
        super(exceptions, args);
    }
}
