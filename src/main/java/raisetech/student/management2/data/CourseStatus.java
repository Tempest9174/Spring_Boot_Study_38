package raisetech.student.management2.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 受講生コースの申込状況。
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseStatus {

  private String id;
  private String studentCourseId;
  private String status;
}
