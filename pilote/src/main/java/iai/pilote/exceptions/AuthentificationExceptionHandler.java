package iai.pilote.exceptions;

import iai.pilote.exceptions.IdentifiantsInvalidesException;

import iai.pilote.exceptions.MotDePasseInvalideException;

import iai.pilote.exceptions.AuthentificationExceptionHandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthentificationExceptionHandler {

    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ProblemDetail gererIdentifiantsInvalides(
            IdentifiantsInvalidesException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage());
    }
    @ExceptionHandler(MotDePasseInvalideException.class)
    public ProblemDetail gererMotDePasseInvalide(
            MotDePasseInvalideException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage());
    }    
}