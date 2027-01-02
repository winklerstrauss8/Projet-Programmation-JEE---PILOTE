package iai.pilote.exceptions;

import iai.pilote.exceptions.OrganisationExistanteException;

import iai.pilote.exceptions.OrganisationIntrouvableException;

import iai.pilote.exceptions.OrganisationExceptionHandler;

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