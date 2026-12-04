package raisetech.student.management2.exception;

import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex) {
    List<ErrorResponse.FieldErrorDetail> errors = ex.getBindingResult().getFieldErrors().stream()
        .map(this::toFieldError)
        .collect(Collectors.toList());
    return badRequest("入力内容に誤りがあります", errors);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
    List<ErrorResponse.FieldErrorDetail> errors = ex.getConstraintViolations().stream()
        .map(error -> new ErrorResponse.FieldErrorDetail(
            lastPathElement(error.getPropertyPath().toString()), error.getMessage()))
        .collect(Collectors.toList());
    return badRequest("入力内容に誤りがあります", errors);
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  public ResponseEntity<ErrorResponse> handleHandlerMethodValidation(
      HandlerMethodValidationException ex) {
    List<ErrorResponse.FieldErrorDetail> errors = new ArrayList<>();
    ex.getAllValidationResults().forEach(result -> result.getResolvableErrors().forEach(error ->
        errors.add(new ErrorResponse.FieldErrorDetail(
            result.getMethodParameter().getParameterName(),
            error.getDefaultMessage()))));
    return badRequest("入力内容に誤りがあります", errors);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
    return badRequest(ex.getName() + "の形式が正しくありません", List.of());
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleMessageNotReadable(HttpMessageNotReadableException ex) {
    return badRequest("リクエストボディの形式が正しくありません", List.of());
  }

  @ExceptionHandler({BadRequestException.class, IllegalArgumentException.class})
  public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex) {
    return badRequest(ex.getMessage(), List.of());
  }

  @ExceptionHandler({StudentNotFoundException.class, CourseStatusNotFoundException.class})
  public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
    return response(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception ex) {
    if (ex instanceof org.springframework.web.ErrorResponse springError) {
      int statusValue = springError.getStatusCode().value();
      HttpStatus status = HttpStatus.resolve(statusValue);
      String error = status == null ? springError.getStatusCode().toString()
          : status.getReasonPhrase();
      String message = statusValue == HttpStatus.NOT_FOUND.value()
          ? "指定されたURLは存在しません"
          : statusValue == HttpStatus.METHOD_NOT_ALLOWED.value()
              ? "このURLでは、このHTTPメソッドは使えません"
              : "リクエストを処理できませんでした";
      if (statusValue >= 500) {
        logger.error("標準例外が発生しました", ex);
      }
      if (status == null) {
        return ResponseEntity.status(springError.getStatusCode()).body(
            new ErrorResponse(statusValue, error, message, List.of()));
      }
      return response(status, message, List.of());
    }
    logger.error("予期しないエラーが発生しました", ex);
    return response(HttpStatus.INTERNAL_SERVER_ERROR, "サーバーでエラーが発生しました", List.of());
  }

  private ErrorResponse.FieldErrorDetail toFieldError(FieldError error) {
    String message = error.getCodes() != null
        && Arrays.stream(error.getCodes()).anyMatch(code -> code.startsWith("typeMismatch"))
        ? error.getField() + "の形式が正しくありません"
        : error.getDefaultMessage();
    return new ErrorResponse.FieldErrorDetail(error.getField(), message);
  }

  private ResponseEntity<ErrorResponse> badRequest(String message,
      List<ErrorResponse.FieldErrorDetail> errors) {
    return response(HttpStatus.BAD_REQUEST, message, errors);
  }

  private ResponseEntity<ErrorResponse> response(HttpStatus status, String message,
      List<ErrorResponse.FieldErrorDetail> errors) {
    if (status.is4xxClientError()) {
      logger.warn("{}: {}", status.value(), message);
    }
    return ResponseEntity.status(status)
        .body(new ErrorResponse(status.value(), status.getReasonPhrase(), message, errors));
  }

  private String lastPathElement(String path) {
    int index = path.lastIndexOf('.');
    return index >= 0 ? path.substring(index + 1) : path;
  }
}
