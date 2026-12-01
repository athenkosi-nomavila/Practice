package api;

import api.RobotExceptions.InvalidRequestException;
import api.RobotExceptions.NotPlacedException;
import api.RobotExceptions.OffTableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns errors into RFC 9457 problem details (application/problem+json), so
 * every client gets the same error shape: {type, title, status, detail, instance}.
 * Extending ResponseEntityExceptionHandler covers framework errors too, such as
 * malformed JSON or an unknown facing value.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(NotPlacedException.class)
    public ProblemDetail notPlaced(NotPlacedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(OffTableException.class)
    public ProblemDetail offTable(OffTableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ProblemDetail invalid(InvalidRequestException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
