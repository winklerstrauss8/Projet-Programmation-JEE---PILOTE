package iai.pilote.organisation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class OrganisationExceptionHandler {

    @ExceptionHandler(OrganisationIntrouvableException.class)
    public ProblemDetail gererOrganisationIntrouvable(
            OrganisationIntrouvableException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage());
    }

    @ExceptionHandler(OrganisationExistanteException.class)
    public ProblemDetail gererOrganisationExistante(
            OrganisationExistanteException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());
    }
}