package it.alessia.citarella.nis2_notifiche.api;

import it.alessia.citarella.nis2_notifiche.validazione.DocumentoIncompletoException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Errori delle API in formato standard "Problem Details" (RFC 9457).
 */
@RestControllerAdvice(annotations = RestController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiGestoreErrori {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail richiestaNonValida(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail operazioneNonPermessa(IllegalStateException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DocumentoIncompletoException.class)
    public ProblemDetail documentoIncompleto(DocumentoIncompletoException e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(422), e.getMessage());
        problema.setProperty("campiMancanti", e.getCampiMancanti());
        return problema;
    }

}