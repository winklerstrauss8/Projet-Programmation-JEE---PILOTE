package iai.pilote.exceptions;

import iai.pilote.exceptions.NotificationExceptionHandler;

import iai.pilote.exceptions.NotificationIntrouvableException;

import iai.pilote.exceptions.NotificationDoublonException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class NotificationExceptionHandler {

    @ExceptionHandler(NotificationIntrouvableException.class)
    public ProblemDetail gererNotificationIntrouvable(
            NotificationIntrouvableException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage());
    }

    @ExceptionHandler(NotificationDoublonException.class)
    public ProblemDetail gererNotificationDoublon(
            NotificationDoublonException exception) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage());
    }
}