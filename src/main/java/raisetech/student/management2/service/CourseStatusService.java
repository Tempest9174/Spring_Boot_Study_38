package raisetech.student.management2.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import raisetech.student.management2.data.CourseStatus;
import raisetech.student.management2.exception.CourseStatusNotFoundException;
import raisetech.student.management2.repository.CourseStatusRepository;

/**
 * 受講生コースの申込状況を扱うサービス。
 */
@Service
public class CourseStatusService {

  private final CourseStatusRepository repository;

  public CourseStatusService(CourseStatusRepository repository) {
    this.repository = repository;
  }

  /**
   * 申込状況を全件取得します。
   *
   * @return 申込状況の一覧
   */
  public List<CourseStatus> searchCourseStatusList() {
    return repository.search();
  }

  /**
   * 受講生コースIDに紐づく申込状況を取得します。
   *
   * @param studentCourseId 受講生コースID
   * @return 申込状況
   */
  public CourseStatus searchCourseStatus(String studentCourseId) {
    CourseStatus courseStatus = repository.searchByStudentCourseId(studentCourseId);
    if (courseStatus == null) {
      throw new CourseStatusNotFoundException(
          "指定された受講生コースの申込状況が見つかりません: " + studentCourseId);
    }
    return courseStatus;
  }

  /**
   * 受講生コースIDに紐づく申込状況を更新します。
   *
   * @param studentCourseId 受講生コースID
   * @param status 更新する申込状況
   * @return 更新後の申込状況
   */
  @Transactional
  public CourseStatus updateCourseStatus(String studentCourseId, String status) {
    CourseStatus courseStatus = searchCourseStatus(studentCourseId);
    courseStatus.setStatus(status);
    repository.updateCourseStatus(courseStatus);
    return courseStatus;
  }
}
