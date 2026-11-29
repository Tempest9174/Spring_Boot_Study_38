package raisetech.student.management2.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import raisetech.student.management2.domain.StudentSearchCriteria;

class StudentSearchCriteriaNormalizerTest {

  private final StudentSearchCriteriaNormalizer sut = new StudentSearchCriteriaNormalizer();

  @Test
  void 正常系_ひらがなをカタカナに変換できること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setKanaName("やまだ");

    sut.normalize(criteria);

    assertEquals("ヤマダ", criteria.getKanaName());
  }

  @Test
  void 正常系_半角カナを全角カタカナに変換できること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setKanaName("ﾔﾏﾀﾞ");

    sut.normalize(criteria);

    assertEquals("ヤマダ", criteria.getKanaName());
  }

  @Test
  void 正常系_氏名から半角と全角の空白を除去できること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setName("山田　太郎");

    sut.normalize(criteria);

    assertEquals("山田太郎", criteria.getName());
  }

  @Test
  void 正常系_LIKEのパーセントをエスケープできること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setName("50%");

    sut.normalize(criteria);

    assertEquals("50\\%", criteria.getName());
  }

  @Test
  void 正常系_LIKEの特殊文字をすべてエスケープできること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setName("%_\\");

    sut.normalize(criteria);

    assertEquals("\\%\\_\\\\", criteria.getName());
  }

  @Test
  void 正常系_nullと空文字はnullに正規化できること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setName(null);
    criteria.setKanaName("");

    sut.normalize(criteria);

    assertNull(criteria.getName());
    assertNull(criteria.getKanaName());
  }
}
