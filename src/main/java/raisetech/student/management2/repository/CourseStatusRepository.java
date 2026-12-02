package raisetech.student.management2.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import raisetech.student.management2.data.CourseStatus;

/**
 * 受講生コースの申込状況を扱うレポジトリ。
 */
@Mapper
public interface CourseStatusRepository {

  /**
   * 申込状況を全件取得します。
   *
   * @return 申込状況の一覧
   */
  List<CourseStatus> search();

  /**
   * 受講生コースIDに紐づく申込状況を取得します。
   *
   * @param studentCourseId 受講生コースID
   * @return 申込状況
   */
  CourseStatus searchByStudentCourseId(String studentCourseId);

  /**
   * 申込状況を登録します。
   *
   * @param courseStatus 申込状況
   */
  void registerCourseStatus(CourseStatus courseStatus);

  /**
   * 申込状況を更新します。
   *
   * @param courseStatus 申込状況
   */
  void updateCourseStatus(CourseStatus courseStatus);
}
