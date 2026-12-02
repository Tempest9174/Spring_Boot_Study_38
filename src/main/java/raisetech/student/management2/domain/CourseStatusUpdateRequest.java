package raisetech.student.management2.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * 受講生コースの申込状況更新リクエスト。
 */
@Getter
@Setter
public class CourseStatusUpdateRequest {

  @NotBlank(message = "status は必須です")
  @Pattern(
      regexp = "^(仮申込|本申込|受講中|受講終了)$",
      message = "status は仮申込・本申込・受講中・受講終了のいずれかを指定してください")
  @Schema(
      description = "更新する申込状況",
      example = "本申込",
      allowableValues = {"仮申込", "本申込", "受講中", "受講終了"})
  private String status;
}
