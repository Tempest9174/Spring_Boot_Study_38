package raisetech.student.management2.controller;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import raisetech.student.management2.data.CourseStatus;
import raisetech.student.management2.exception.CourseStatusNotFoundException;
import raisetech.student.management2.service.CourseStatusService;

@WebMvcTest(CourseStatusController.class)
class CourseStatusControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private CourseStatusService service;

  @Test
  void 正常系_全件取得で200が返ること() throws Exception {
    when(service.searchCourseStatusList())
        .thenReturn(List.of(new CourseStatus("1", "1", "仮申込")));

    mockMvc.perform(get("/courseStatuses"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("1"))
        .andExpect(jsonPath("$[0].studentCourseId").value("1"))
        .andExpect(jsonPath("$[0].status").value("仮申込"));

    verify(service).searchCourseStatusList();
  }

  @Test
  void 正常系_1件取得で200が返ること() throws Exception {
    when(service.searchCourseStatus("1"))
        .thenReturn(new CourseStatus("1", "1", "仮申込"));

    mockMvc.perform(get("/studentsCourses/1/status"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("1"))
        .andExpect(jsonPath("$.studentCourseId").value("1"))
        .andExpect(jsonPath("$.status").value("仮申込"));

    verify(service).searchCourseStatus("1");
  }

  @Test
  void 正常系_更新で200と更新後の値が返ること() throws Exception {
    when(service.updateCourseStatus("1", "本申込"))
        .thenReturn(new CourseStatus("1", "1", "本申込"));

    mockMvc.perform(put("/studentsCourses/1/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"status\":\"本申込\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("1"))
        .andExpect(jsonPath("$.studentCourseId").value("1"))
        .andExpect(jsonPath("$.status").value("本申込"));

    verify(service).updateCourseStatus("1", "本申込");
  }

  @Test
  void 異常系_不正な申込状況で400が返ること() throws Exception {
    mockMvc.perform(put("/studentsCourses/1/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"status\":\"申込取消\"}"))
        .andExpect(status().isBadRequest());

    verify(service, never()).updateCourseStatus("1", "申込取消");
  }

  @Test
  void 異常系_存在しない受講生コースIDで404が返ること() throws Exception {
    when(service.searchCourseStatus("999"))
        .thenThrow(new CourseStatusNotFoundException(
            "指定された受講生コースの申込状況が見つかりません: 999"));

    mockMvc.perform(get("/studentsCourses/999/status"))
        .andExpect(status().isNotFound());

    verify(service).searchCourseStatus("999");
  }

  @Test
  void 異常系_存在しない申込状況のとき404がエラー形式で返ること() throws Exception {
    when(service.searchCourseStatus("999"))
        .thenThrow(new CourseStatusNotFoundException("申込状況が見つかりません"));

    mockMvc.perform(get("/studentsCourses/999/status"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").value("申込状況が見つかりません"));
  }

  @Test
  void 異常系_更新の申込状況が不正なときエラー項目にstatusが返ること() throws Exception {
    mockMvc.perform(put("/studentsCourses/1/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"status\":\"申込取消\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("status"));
  }

  @Test
  void 異常系_受講生コースIDが数字でないとき400が返ること() throws Exception {
    mockMvc.perform(get("/studentsCourses/abc/status"))
        .andExpect(status().isBadRequest());

    verify(service, never()).searchCourseStatus("abc");
  }
}
