package raisetech.student.management2.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import raisetech.student.management2.data.CourseStatus;
import raisetech.student.management2.domain.CourseStatusUpdateRequest;
import raisetech.student.management2.exception.BadRequestException;
import raisetech.student.management2.exception.ErrorResponse;
import raisetech.student.management2.service.CourseStatusService;

/**
 * 受講生コースの申込状況を扱うREST API。
 */
@RestController
public class CourseStatusController {

  private final CourseStatusService service;

  public CourseStatusController(CourseStatusService service) {
    this.service = service;
  }

  /**
   * 申込状況を全件取得します。
   *
   * @return 申込状況の一覧
   */
  @Operation(summary = "申込状況一覧取得", description = "受講生コースの申込状況を全件取得します", responses = {
      @ApiResponse(responseCode = "200", description = "取得の成功",
          content = @Content(mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = CourseStatus.class))))
  })
  @GetMapping("/courseStatuses")
  public List<CourseStatus> getCourseStatusList() {
    return service.searchCourseStatusList();
  }

  /**
   * 受講生コースIDに紐づく申込状況を取得します。
   *
   * @param studentCourseId 受講生コースID
   * @return 申込状況
   */
  @Operation(summary = "申込状況取得", description = "受講生コースIDに紐づく申込状況を取得します", responses = {
      @ApiResponse(responseCode = "200", description = "取得の成功",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = CourseStatus.class))),
      @ApiResponse(responseCode = "400", description = "受講生コースIDが不正です",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "申込状況が見つかりません",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping("/studentsCourses/{studentCourseId}/status")
  public CourseStatus getCourseStatus(@PathVariable String studentCourseId) {
    validateStudentCourseId(studentCourseId);
    return service.searchCourseStatus(studentCourseId);
  }

  /**
   * 受講生コースIDに紐づく申込状況を更新します。
   *
   * @param studentCourseId 受講生コースID
   * @param request 更新内容
   * @return 更新後の申込状況
   */
  @Operation(summary = "申込状況更新", description = "受講生コースIDに紐づく申込状況を更新します", responses = {
      @ApiResponse(responseCode = "200", description = "更新の成功",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = CourseStatus.class))),
      @ApiResponse(responseCode = "400", description = "受講生コースIDまたは申込状況が不正です",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "申込状況が見つかりません",
          content = @Content(mediaType = "application/json",
              schema = @Schema(implementation = ErrorResponse.class)))
  })
  @PutMapping("/studentsCourses/{studentCourseId}/status")
  public CourseStatus updateCourseStatus(
      @PathVariable String studentCourseId,
      @Valid @RequestBody CourseStatusUpdateRequest request) {
    validateStudentCourseId(studentCourseId);
    return service.updateCourseStatus(studentCourseId, request.getStatus());
  }

  private void validateStudentCourseId(String studentCourseId) {
    if (!studentCourseId.matches("\\d+")) {
      throw new BadRequestException("受講生コースIDは数字で指定してください");
    }
  }
}
