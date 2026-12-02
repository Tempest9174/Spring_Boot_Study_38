package raisetech.student.management2.service;

import java.text.Normalizer;
import org.springframework.stereotype.Component;
import raisetech.student.management2.domain.StudentSearchCriteria;

/**
 * 受講生の検索条件をデータベースの値に合わせて正規化するクラス。
 */
@Component
public class StudentSearchCriteriaNormalizer {

  /**
   * 検索条件の文字列を正規化します。
   *
   * @param criteria 受講生の検索条件
   */
  public void normalize(StudentSearchCriteria criteria) {
    criteria.setName(escapeLike(removeSpaces(criteria.getName())));
    criteria.setKanaName(escapeLike(normalizeKanaName(criteria.getKanaName())));
    criteria.setArea(trim(criteria.getArea()));
    criteria.setEmail(trim(criteria.getEmail()));
    criteria.setSex(emptyToNull(criteria.getSex()));
  }

  private String normalizeKanaName(String value) {
    String normalized = removeSpaces(value);
    if (normalized == null) {
      return null;
    }

    normalized = Normalizer.normalize(normalized, Normalizer.Form.NFKC);
    StringBuilder katakana = new StringBuilder(normalized.length());
    normalized.chars()
        .map(character -> character >= 'ぁ' && character <= 'ゖ'
            ? character + 0x60
            : character)
        .forEach(katakana::appendCodePoint);
    return katakana.toString();
  }

  private String removeSpaces(String value) {
    if (value == null) {
      return null;
    }
    return emptyToNull(value.replace(" ", "").replace("　", ""));
  }

  private String trim(String value) {
    if (value == null) {
      return null;
    }
    return emptyToNull(value.strip());
  }

  private String emptyToNull(String value) {
    return value == null || value.isEmpty() ? null : value;
  }

  private String escapeLike(String value) {
    if (value == null) {
      return null;
    }
    return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }
}
