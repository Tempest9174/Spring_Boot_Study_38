package raisetech.student.management2.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "エラーレスポンス")
public class ErrorResponse {
  @Schema(description = "HTTPステータスコード", example = "400")
  private int status;

  @Schema(description = "ステータスの英語名", example = "Bad Request")
  private String error;

  @Schema(description = "利用者向けのメッセージ", example = "入力内容に誤りがあります")
  private String message;

  @Schema(description = "項目ごとの入力エラー")
  private List<FieldErrorDetail> errors = new ArrayList<>();

  public ErrorResponse(int status, String error, String message) {
    this.status = status;
    this.error = error;
    this.message = message;
  }

  public ErrorResponse(int status, String error, String message, List<FieldErrorDetail> errors) {
    this(status, error, message);
    this.errors = errors == null ? new ArrayList<>() : errors;
  }

  public int getStatus() {
    return status;
  }

  public void setStatus(int status) {
    this.status = status;
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public List<FieldErrorDetail> getErrors() {
    return errors;
  }

  public void setErrors(List<FieldErrorDetail> errors) {
    this.errors = errors == null ? new ArrayList<>() : errors;
  }

  @Schema(description = "項目ごとの入力エラー")
  public static class FieldErrorDetail {
    @Schema(description = "エラー項目", example = "courseStatus")
    private String field;

    @Schema(description = "エラーメッセージ", example = "入力値が不正です")
    private String message;

    public FieldErrorDetail(String field, String message) {
      this.field = field;
      this.message = message;
    }

    public String getField() {
      return field;
    }

    public String getMessage() {
      return message;
    }
  }
}
