package raisetech.student.management2.service;

import static java.time.LocalDate.now;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.messageresolver.IMessageResolver;
import raisetech.student.management2.controller.converter.StudentConverter;
import raisetech.student.management2.data.CourseStatus;
import raisetech.student.management2.data.StudentsCourse;
import raisetech.student.management2.data.Student;
import raisetech.student.management2.domain.StudentDetail;
import raisetech.student.management2.domain.StudentSearchCriteria;
import raisetech.student.management2.exception.BadRequestException;
import raisetech.student.management2.exception.StudentNotFoundException;
import raisetech.student.management2.repository.CourseStatusRepository;
import raisetech.student.management2.repository.StudentRepository;

  /**
  * 受講生情報を取り扱うサービス
  * 検索や・登録更新処理を行う
  */
  @Service
  public class StudentService {

  private StudentRepository repository;
  private CourseStatusRepository courseStatusRepository;
  private StudentConverter converter;
  private StudentSearchCriteriaNormalizer criteriaNormalizer;


  @Autowired
  public StudentService(StudentRepository repository, CourseStatusRepository courseStatusRepository,
      StudentConverter converter,
      StudentSearchCriteriaNormalizer criteriaNormalizer) {
    this.converter = converter;
    this.repository = repository;
    this.courseStatusRepository = courseStatusRepository;
    this.criteriaNormalizer = criteriaNormalizer;
  }

  /**
   * 受講生詳細の一覧検索
   *  *全件検索の為、条件指定は行いません。
   * @return 受講生詳細一覧(全件)
   */
  public List<StudentDetail> searchStudentList() {
      List<Student> studentList = repository.search();
      List<StudentsCourse> studentCourseList = repository.searchStudentCourseList();
    return converter.convertStudentDetails(studentList, studentCourseList);
  }

  /**
   * 指定された条件で受講生詳細を検索します。
   *
   * @param criteria 受講生の検索条件
   * @return 検索条件に一致する受講生詳細一覧
   */
  public List<StudentDetail> searchStudents(StudentSearchCriteria criteria) {
    criteriaNormalizer.normalize(criteria);
    if (criteria.getAgeFrom() != null && criteria.getAgeTo() != null
        && criteria.getAgeFrom() > criteria.getAgeTo()) {
      throw new BadRequestException("最小年齢は最大年齢以下を指定してください");
    }

    List<Student> students = repository.searchStudents(criteria);
    if (students.isEmpty()) {
      return List.of();
    }

    List<String> studentIds = students.stream().map(Student::getId).toList();
    List<StudentsCourse> courses = repository.searchStudentCoursesByStudentIds(studentIds);
    return converter.convertStudentDetails(students, courses);
  }
  //   レッスン24：return repository.search().stream()
  //.filter(student -> student.getAge() > 30).collect(Collectors.toList());

  /**
   * 受講生詳細検索
   * IDに紐づく受講生情報を取得したあと、その受講生に紐づく受講生コース情報を取得し設定
   * @param id 受講生ID
   * @return 受講生
   */
  public  StudentDetail searchStudent(String id) {

      Student student = repository.searchStudent(id);
       if (Objects.isNull(student)) {

        throw new StudentNotFoundException("指定されたIDの学生が見つかりません: " + id);
      }
      List<StudentsCourse> studentCourse = repository.searchStudentCourse(student.getId());
      return new StudentDetail(student, studentCourse);
  }


    /**
     * 受講生コース検索を行う
     * 全件検索を行うため条件指定は行わない
     *
     * @return 受講生コース一覧
     */
    public List<StudentsCourse> searchCourseList () {
      return repository.searchStudentCourseList();

    }

    /**
     * 受講生詳細の登録を行う
     * 受講生とコース情報を個別に登録し、受講生コース情報には受講生情報を紐づける値や日付を設定（コース開始日）
     * @param studentDetail 受講生詳細
     *
     * @return 登録情報を付与した受講生詳細
     */
    @Transactional
    public StudentDetail registerStudent (StudentDetail studentDetail){
      //準備
      Student student = studentDetail.getStudent();
      //やりたいこと
      repository.registerStudent(student);
      studentDetail.getStudentsCourseList().forEach(studentsCourse -> {
        initStudentCourse(studentsCourse, student);
        //TODO：講師はstudent.getId()にしている。付けるとエラー
        repository.registerStudentCourse(studentsCourse);
        registerInitialCourseStatus(studentsCourse);
      });
      return studentDetail;
    }

    /**
     * 受講生コース情報を登録する際の初期化を行う
     * @param studentsCourse 受講生コース情報
     * @param student 受講生
     */
    private void initStudentCourse (StudentsCourse studentsCourse, Student student){
      Date now = Date.valueOf(now());
      studentsCourse.setStudentId(student.getId());
      //TODO: Dateの設定が相違
      studentsCourse.setCourseStartAt(now);
      studentsCourse.setCourseEndAt(Date.valueOf(now().plusYears(1)));
    }
//TODO: コース情報の登録も行う

  /**
   * 受講生コース情報の登録を行う
   * @param studentsCourse 受講生コース情報
   */
//  @Transactional
//  public void registerStudentCourse (StudentsCourse studentsCourse){
//    Date now = Date.valueOf(now());
//    if (studentsCourse == null) {
//      throw new IllegalArgumentException("studentsCourse は必須です");
//    }
//
//    //ダミー出力
//    System.out.println("受講生コース情報の登録を行います");
//    studentsCourse.setCourseStartAt(now);
//    studentsCourse.setCourseEndAt(Date.valueOf(now().plusYears(1)));
//
//    //コース名が重複していた場合エラー表示で中止
//    if (repository.searchStudentCourse(studentsCourse.getStudentId())
//        .stream()
//        .anyMatch(course -> course.getCourseName().equals(studentsCourse.getCourseName()))) {
//      throw new IllegalArgumentException("コース名が重複しています");
//    }
//    //コース名が重複していない場合は登録
//    repository.registerStudentCourse(studentsCourse);
//  }

  @Transactional
  public void registerStudentCourse (StudentsCourse studentsCourse){
    Date now = Date.valueOf(LocalDate.now());
    if (studentsCourse == null) {
      throw new IllegalArgumentException("studentsCourse は必須です");
    }

    System.out.println("受講生コース情報の登録を行います");
    studentsCourse.setCourseStartAt(now);
    studentsCourse.setCourseEndAt(Date.valueOf(LocalDate.now().plusYears(1)));

    List<StudentsCourse> existingCourses = repository.searchStudentCourse(studentsCourse.getStudentId());
    System.out.println("既存コース: " + existingCourses);

    boolean duplicated = existingCourses.stream()
        .anyMatch(course -> course.getCourseName().trim().equalsIgnoreCase(studentsCourse.getCourseName().trim()));

    if (duplicated) {
      throw new IllegalArgumentException("コース名が重複しています");
    }

    repository.registerStudentCourse(studentsCourse);
    registerInitialCourseStatus(studentsCourse);
  }

  /**
   * 登録した受講生コースに仮申込を登録します。
   *
   * @param studentsCourse 登録済みの受講生コース
   */
  private void registerInitialCourseStatus(StudentsCourse studentsCourse) {
    CourseStatus courseStatus = new CourseStatus(null, studentsCourse.getId(), "仮申込");
    courseStatusRepository.registerCourseStatus(courseStatus);
  }


    /**
     * 受講生詳細の更新を行う
     * 受講生情報と受講生コース情報を個別に更新する
     * @param studentDetail 受講生詳細
     */
    @Transactional
    public void updateStudent (StudentDetail studentDetail){
      repository.updateStudent(studentDetail.getStudent());
      //学生の登録情報を更新処理する>>駄目な実装か？
      //  studentsCourses.setStudentId(studentDetail.getStudent().getId());
      studentDetail.getStudentsCourseList()
          .forEach(studentCourse -> repository.updateStudentCourse(studentCourse));


    }
  }



