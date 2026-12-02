package raisetech.student.management2.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 受講生コースの申込状況が見つからない場合の例外。
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class CourseStatusNotFoundException extends RuntimeException {

  public CourseStatusNotFoundException(String message) {
    super(message);
  }
}
