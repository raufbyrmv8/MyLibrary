package az.ingress.libraryms.exception;


import az.ingress.common.exception.AbstractException;
import az.ingress.common.exception.ApplicationException;

public class NotFoundException extends ApplicationException {
    public NotFoundException(AbstractException exceptions, Object... args) {
        super(exceptions, args);
    }
}
