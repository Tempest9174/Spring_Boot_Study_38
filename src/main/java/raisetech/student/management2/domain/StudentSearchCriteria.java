package raisetech.student.management2.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * 受講生の検索条件を表すクラス。
 */
@Getter
@Setter
@Schema(description = "受講生の検索条件")
public class StudentSearchCriteria {

  @Schema(description = "氏名（部分一致）", example = "山田")
  private String name;

  @Schema(description = "フリガナ（部分一致）", example = "ヤマダ")
  private String kanaName;

  @Schema(description = "居住地域（完全一致）", example = "東京")
  private String area;

  @Schema(description = "最小年齢", example = "20")
  @Min(value = 0, message = "最小年齢は0以上を入力してください")
  private Integer ageFrom;

  @Schema(description = "最大年齢", example = "30")
  @Min(value = 0, message = "最大年齢は0以上を入力してください")
  private Integer ageTo;

  @Schema(description = "メールアドレス（完全一致）", example = "taro@example.com")
  private String email;

  @Schema(description = "性別（完全一致）", example = "男性")
  @Pattern(regexp = "^(?:男性|女性|その他)?$", message = "性別は男性、女性、その他のいずれかを入力してください")
  private String sex;

  @Schema(description = "申込状況（完全一致）", example = "仮申込",
      allowableValues = {"仮申込", "本申込", "受講中", "受講終了"})
  @Pattern(regexp = "^(?:仮申込|本申込|受講中|受講終了)?$",
      message = "申込状況は仮申込、本申込、受講中、受講終了のいずれかを入力してください")
  private String courseStatus;

  @Schema(description = "論理削除済みの受講生を含めるか", example = "false")
  private boolean includeDeleted;
}
