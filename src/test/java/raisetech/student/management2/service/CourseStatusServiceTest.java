package raisetech.student.management2.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import raisetech.student.management2.data.CourseStatus;
import raisetech.student.management2.exception.CourseStatusNotFoundException;
import raisetech.student.management2.repository.CourseStatusRepository;

@ExtendWith(MockitoExtension.class)
class CourseStatusServiceTest {

  @Mock
  private CourseStatusRepository repository;

  private CourseStatusService sut;

  @BeforeEach
  void before() {
    sut = new CourseStatusService(repository);
  }

  @Test
  void 正常系_全件取得できること() {
    List<CourseStatus> expected = List.of(
        new CourseStatus("1", "1", "仮申込"),
        new CourseStatus("2", "2", "本申込"));
    when(repository.search()).thenReturn(expected);

    List<CourseStatus> actual = sut.searchCourseStatusList();

    assertSame(expected, actual);
    verify(repository).search();
  }

  @Test
  void 正常系_取得できること() {
    CourseStatus expected = new CourseStatus("1", "1", "仮申込");
    when(repository.searchByStudentCourseId("1")).thenReturn(expected);

    CourseStatus actual = sut.searchCourseStatus("1");

    assertSame(expected, actual);
    verify(repository).searchByStudentCourseId("1");
  }

  @Test
  void 正常系_更新できること() {
    CourseStatus courseStatus = new CourseStatus("1", "1", "仮申込");
    when(repository.searchByStudentCourseId("1")).thenReturn(courseStatus);

    CourseStatus actual = sut.updateCourseStatus("1", "本申込");

    assertSame(courseStatus, actual);
    assertEquals("本申込", actual.getStatus());
    verify(repository).updateCourseStatus(courseStatus);
  }

  @Test
  void 異常系_存在しない受講生コースIDで例外になること() {
    when(repository.searchByStudentCourseId("999")).thenReturn(null);

    assertThrows(
        CourseStatusNotFoundException.class,
        () -> sut.updateCourseStatus("999", "本申込"));

    verify(repository, never()).updateCourseStatus(org.mockito.ArgumentMatchers.any());
  }
}
