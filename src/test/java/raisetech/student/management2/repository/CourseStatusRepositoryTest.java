package raisetech.student.management2.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;
import raisetech.student.management2.data.CourseStatus;
import raisetech.student.management2.data.StudentsCourse;

@MybatisTest
@Sql(scripts = {"/repository-schema.sql", "/repository-data.sql"})
class CourseStatusRepositoryTest {

  @Autowired
  private CourseStatusRepository repository;

  @Autowired
  private StudentRepository studentRepository;

  @Test
  void 正常系_全件取得できること() {
    List<CourseStatus> courseStatuses = repository.search();

    assertEquals(8, courseStatuses.size());
  }

  @Test
  void 正常系_受講生コースIDで取得できること() {
    CourseStatus courseStatus = repository.searchByStudentCourseId("1");

    assertNotNull(courseStatus);
    assertEquals("1", courseStatus.getId());
    assertEquals("1", courseStatus.getStudentCourseId());
    assertEquals("仮申込", courseStatus.getStatus());
  }

  @Test
  void 正常系_登録できること() {
    StudentsCourse course = registerCourse();
    CourseStatus courseStatus = new CourseStatus(null, course.getId(), "仮申込");

    repository.registerCourseStatus(courseStatus);

    assertNotNull(courseStatus.getId());
    CourseStatus registered = repository.searchByStudentCourseId(course.getId());
    assertEquals("仮申込", registered.getStatus());
  }

  @Test
  void 正常系_更新できること() {
    CourseStatus courseStatus = repository.searchByStudentCourseId("1");
    courseStatus.setStatus("本申込");

    repository.updateCourseStatus(courseStatus);

    CourseStatus updated = repository.searchByStudentCourseId("1");
    assertEquals("本申込", updated.getStatus());
  }

  @Test
  void 異常系_同じ受講生コースに2件目を登録すると例外になること() {
    CourseStatus duplicate = new CourseStatus(null, "1", "本申込");

    assertThrows(
        DataIntegrityViolationException.class,
        () -> repository.registerCourseStatus(duplicate));
  }

  @Test
  void 異常系_存在しない受講生コースIDで登録すると例外になること() {
    CourseStatus courseStatus = new CourseStatus(null, "999", "仮申込");

    assertThrows(
        DataIntegrityViolationException.class,
        () -> repository.registerCourseStatus(courseStatus));
  }

  private StudentsCourse registerCourse() {
    StudentsCourse course = new StudentsCourse();
    course.setStudentId("2");
    course.setCourseName("Java基礎");
    studentRepository.registerStudentCourse(course);
    return course;
  }
}
