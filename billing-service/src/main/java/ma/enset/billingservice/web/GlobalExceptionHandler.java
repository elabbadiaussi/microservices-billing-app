package ma.enset.billingservice.web;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    ProblemDetail unknownReference(FeignException.NotFound e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Client ou produit introuvable");
    }

    @ExceptionHandler(FeignException.class)
    ProblemDetail serviceUnavailable(FeignException e) {
        log.error("Appel d'un autre service impossible", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Le service des clients ou des produits est indisponible");
    }
}
