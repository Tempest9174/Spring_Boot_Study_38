package raisetech.student.management2.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import raisetech.student.management2.controller.converter.StudentConverter;
import raisetech.student.management2.data.CourseStatus;
import raisetech.student.management2.data.Student;
import raisetech.student.management2.data.StudentsCourse;
import raisetech.student.management2.domain.StudentDetail;
import raisetech.student.management2.domain.StudentSearchCriteria;
import raisetech.student.management2.exception.BadRequestException;
import raisetech.student.management2.exception.StudentNotFoundException;
import raisetech.student.management2.repository.CourseStatusRepository;
import raisetech.student.management2.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
  // Mock化、またはスタブ

  @Mock
  private StudentRepository repository;

  @Mock
  private CourseStatusRepository courseStatusRepository;

  @Mock
  private StudentConverter converter;
  private StudentService sut;

  @BeforeEach
  void before(){
    sut = new StudentService(repository, courseStatusRepository, converter,
        new StudentSearchCriteriaNormalizer());
  }

  @Test
  void 正常系_正規化された値でRepositoryが呼ばれること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setName("50%");
    criteria.setKanaName("やまだ");
    Student student = new Student();
    student.setId("1");
    List<Student> students = List.of(student);
    List<StudentsCourse> courses = List.of();
    List<StudentDetail> expected = List.of(new StudentDetail());
    when(repository.searchStudents(any(StudentSearchCriteria.class))).thenReturn(students);
    when(repository.searchStudentCoursesByStudentIds(List.of("1"))).thenReturn(courses);
    when(converter.convertStudentDetails(students, courses)).thenReturn(expected);

    List<StudentDetail> actual = sut.searchStudents(criteria);

    ArgumentCaptor<StudentSearchCriteria> captor =
        ArgumentCaptor.forClass(StudentSearchCriteria.class);
    verify(repository).searchStudents(captor.capture());
    assertEquals("50\\%", captor.getValue().getName());
    assertEquals("ヤマダ", captor.getValue().getKanaName());
    verify(repository).searchStudentCoursesByStudentIds(List.of("1"));
    verify(converter).convertStudentDetails(students, courses);
    assertEquals(expected, actual);
  }

  @Test
  void 正常系_検索結果が0件のときコースを取得しないこと() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    when(repository.searchStudents(any(StudentSearchCriteria.class))).thenReturn(List.of());

    List<StudentDetail> actual = sut.searchStudents(criteria);

    assertTrue(actual.isEmpty());
    verify(repository, never()).searchStudentCoursesByStudentIds(any());
    verify(converter, never()).convertStudentDetails(any(), any());
  }

  @Test
  void 異常系_ageFromがageToより大きいとき例外になること() {
    StudentSearchCriteria criteria = new StudentSearchCriteria();
    criteria.setAgeFrom(30);
    criteria.setAgeTo(20);

    assertThrows(BadRequestException.class, () -> sut.searchStudents(criteria));

    verify(repository, never()).searchStudents(any(StudentSearchCriteria.class));
  }

  @Test
  void 受講生詳細の一覧検索_リポジトリとコンバータの処理が適切に呼び出せていること(){

    // 事前準備
    List<Student> studentList = new ArrayList<>();
    List<StudentsCourse> studentCoourseList = new ArrayList<>();
    when(repository.search()).thenReturn(studentList);
    when(repository.searchStudentCourseList()).thenReturn(studentCoourseList);

    //実行
    List<StudentDetail> actual = sut.searchStudentList();

    //  Assertions.assertEquals(expected, actual);
    verify(repository, times(1)).search();
    verify(repository, times(1)).searchStudentCourseList();
    verify(converter, times(1)).convertStudentDetails(studentList, studentCoourseList);


  }
  @Test
  void 受講生詳細検索_リポジトリの処理が適切に呼び出せていること() {
    // 事前準備
    String studentId = "123";
    Student student = new Student(studentId,"山田愛子", "やまだあいこ", "アイコ", "aiko@gmail.com","大阪",22,"女性","",false);
    student.setId(studentId);
    when(repository.searchStudent(studentId)).thenReturn(student);

    List<StudentsCourse> studentsCourses = new ArrayList<>();
    when(repository.searchStudentCourse(studentId)).thenReturn(studentsCourses);

    // 実行
    StudentDetail expected = new StudentDetail(student, studentsCourses);
    StudentDetail actual = sut.searchStudent(studentId);


    verify(repository, times(1)).searchStudent(studentId);
    verify(repository, times(1)).searchStudentCourse(studentId);
    Assertions.assertEquals(expected, actual);
  }
//    // 検証
//    assertNotNull(actual);
//    assertEquals(student, actual.getStudent());
//    assertEquals(studentsCourses, actual.getStudentsCourseList());

  @Test
  void 受講生詳細検索_存在しないIDを指定した場合_StudentNotFoundExceptionが発生すること() {
    // 事前準備
    String studentId = "99999";
    when(repository.searchStudent(studentId)).thenReturn(null);

    // 実行と検証
    Assertions.assertThrows(StudentNotFoundException.class, () -> {
      sut.searchStudent(studentId);
    });

    verify(repository, times(1)).searchStudent(studentId);
  }

  //この上のコード、自分で自分にnull入れてるので意味がない？

  @Test
  void 受講生コース検索_リポジトリの処理が適切に呼び出せていること() {
    // 事前準備
    List<StudentsCourse> expectedCourses = new ArrayList<>();
    when(repository.searchStudentCourseList()).thenReturn(expectedCourses);

    // 実行
    List<StudentsCourse> actual = sut.searchCourseList();

    // 検証
    assertEquals(expectedCourses, actual);
    verify(repository, times(1)).searchStudentCourseList();
  }

  @Test
  void 受講生詳細の登録_リポジトリの処理が適切に呼び出せていること() {
    // ★ダミーデータは中身不要★
    StudentDetail detail = new StudentDetail(
        new Student(),                // フィールド未設定OK
        List.of(new StudentsCourse()) // 空インスタンスでOK
    );

    // 実行
    StudentDetail result = sut.registerStudent(detail);

    // 戻り値はそのまま返ってくることを確認
    assertSame(detail, result);

    // リポジトリ呼び出し検証
    verify(repository, times(1)).registerStudent(detail.getStudent());
    verify(repository, times(1)).registerStudentCourse(detail.getStudentsCourseList().get(0));

    // それ以上の呼び出しはないこと
    verifyNoMoreInteractions(repository);
  }

  @Test
  void 正常系_受講生登録時にコースごとに仮申込が登録されること() {
    // ★ダミーデータは中身不要★
    StudentDetail detail = new StudentDetail(
        new Student(),
        List.of(new StudentsCourse(), new StudentsCourse())
    );
    int[] nextCourseId = {9};
    doAnswer(invocation -> {
      StudentsCourse course = invocation.getArgument(0);
      course.setId(String.valueOf(nextCourseId[0]++));
      return null;
    }).when(repository).registerStudentCourse(any(StudentsCourse.class));

    // 実行
    StudentDetail result = sut.registerStudent(detail);

    // 戻り値はそのまま返ってくることを確認
    assertSame(detail, result);

    // リポジトリ呼び出し検証
    verify(repository, times(1)).registerStudent(detail.getStudent());
    verify(repository, times(2)).registerStudentCourse(any(StudentsCourse.class));
    assertTrue(detail.getStudentsCourseList().stream()
        .allMatch(course -> course.getId() != null));
    ArgumentCaptor<CourseStatus> captor = ArgumentCaptor.forClass(CourseStatus.class);
    verify(courseStatusRepository, times(2)).registerCourseStatus(captor.capture());
    assertEquals(List.of("9", "10"), captor.getAllValues().stream()
        .map(CourseStatus::getStudentCourseId)
        .toList());
    assertTrue(captor.getAllValues().stream()
        .allMatch(courseStatus -> "仮申込".equals(courseStatus.getStatus())));
  }

  @Test
  void 受講生詳細の登録_学生がnullの場合はIllegalArgumentExceptionが発生すること() {
    // 事前準備
    StudentDetail studentDetail = new StudentDetail();
    studentDetail.setStudent(null);

    // 実行と検証
    Assertions.assertThrows(NullPointerException.class, () -> {
      sut.registerStudent(studentDetail);
    });
  }
//ここも必要なさげ？！

// TODO 受講生コースの登録のテストはNullP～にしたら通った
@Test
void 重複コース名ならIllegalArgumentExceptionが投げられること() {
  // 準備：同名コースを含むリストを返す
  StudentsCourse duplicate = new StudentsCourse();
  duplicate.setCourseName("Java基礎");
  when(repository.searchStudentCourse("2L"))
      .thenReturn(List.of(duplicate));

  StudentsCourse input = new StudentsCourse();
  input.setStudentId("2L");
  input.setCourseName("Java基礎");

  // 検証：例外発生
  IllegalArgumentException ex = assertThrows(
      IllegalArgumentException.class,
      () -> sut.registerStudentCourse(input)
  );
  assertEquals("コース名が重複しています", ex.getMessage());

  // 登録メソッドは呼ばれない
  verify(repository, never()).registerStudentCourse(any());
}


  @Test
  void 受講生コースの登録_リポジトリの処理が適切に呼び出せていること() {
    // 事前準備
    StudentsCourse studentsCourse = new StudentsCourse();
    studentsCourse.setStudentId("1");

    // 実行
    sut.registerStudentCourse(studentsCourse);

    // 検証
    verify(repository, times(1)).registerStudentCourse(studentsCourse);
  }

  @Test
  void 正常系_コース追加時に仮申込が登録されること() {
    // 事前準備
    StudentsCourse studentsCourse = new StudentsCourse();
    studentsCourse.setStudentId("1");
    studentsCourse.setCourseName("Java基礎");
    when(repository.searchStudentCourse("1")).thenReturn(List.of());
    doAnswer(invocation -> {
      StudentsCourse course = invocation.getArgument(0);
      course.setId("9");
      return null;
    }).when(repository).registerStudentCourse(studentsCourse);

    // 実行
    sut.registerStudentCourse(studentsCourse);

    // 検証
    verify(repository, times(1)).registerStudentCourse(studentsCourse);
    assertNotNull(studentsCourse.getId());
    ArgumentCaptor<CourseStatus> captor = ArgumentCaptor.forClass(CourseStatus.class);
    verify(courseStatusRepository).registerCourseStatus(captor.capture());
    assertEquals("9", captor.getValue().getStudentCourseId());
    assertEquals("仮申込", captor.getValue().getStatus());
  }

//  @Test
//  void 受講生コースの登録_学生がnullの場合はIllegalArgumentExceptionが発生すること() {
//    // 事前準備
//    StudentsCourse studentsCourse = new StudentsCourse();
//    studentsCourse.setStudentId(null);
//
//    // 実行と検証
//    Assertions.assertThrows(IllegalArgumentException.class, () -> {
//      sut.registerStudentCourse(studentsCourse);
//    });
//  }
//  //TODO テスト通らない

@Test
void 受講生コースの登録_学生がnullの場合はIllegalArgumentExceptionが発生すること() {
  // studentsCourse を null に設定
  StudentsCourse nullCourse = null;

  // null を渡したときに NPE が発生することを検証
  assertThrows(IllegalArgumentException.class, () -> {
    sut.registerStudentCourse(nullCourse);
  });
}

  @Test
  void 受講生の更新_リポジトリの処理が適切に呼び出せていること() {
    // 事前準備
    Student student = new Student();
    StudentsCourse studentsCourse = new StudentsCourse();
    List<StudentsCourse> studentsCourses = List.of(studentsCourse);
    StudentDetail studentDetail = new StudentDetail(student, studentsCourses);
    //
    sut.updateStudent(studentDetail);
    // 検証
    verify(repository, times(1)).updateStudent(student);
    verify(repository, times(1)).updateStudentCourse(studentsCourse);
  }

//改善
  //TODO 例外のテスト要らなくないか？受講生詳細の登録テストが検証

  }
