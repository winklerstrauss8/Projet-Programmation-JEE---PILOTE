package iai.pilote.exceptions;

import iai.pilote.exceptions.ContactClientExceptionHandler;

import iai.pilote.exceptions.ContactClientIntrouvableException;

import iai.pilote.exceptions.ContactClientExistantException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ContactClientExceptionHandler {

    @ExceptionHandler(ContactClientIntrouvableException.class)
    public ProblemDetail gererContactClientIntrouvable(
            ContactClientIntrouvableException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage());
    }

    @ExceptionHandler(ContactClientExistantException.class)
    public ProblemDetail gererContactClientExistant(
            ContactClientExistantException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());
    }
}