package az.ingress.common.exception;

import org.springframework.http.HttpStatus;

public interface AbstractException {
    String getKey();
    String getDetail();
    HttpStatus getStatus();
}
