package raisetech.student.management2;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:course-status;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
@AutoConfigureMockMvc
@Sql(scripts = {"/repository-schema.sql", "/repository-data.sql"})
class CourseStatusIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void 正常系_コース付きで受講生を登録すると仮申込で取得でき本申込に更新できること() throws Exception {
    mockMvc.perform(post("/registerStudent")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "student": {
                    "name": "申込太郎",
                    "kanaName": "モウシコミタロウ",
                    "nickName": "たろう",
                    "email": "course-status@example.com",
                    "area": "東京",
                    "age": 25,
                    "sex": "男性",
                    "remark": "結合テスト"
                  },
                  "studentsCourseList": [
                    {
                      "courseName": "Java応用"
                    }
                  ]
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.studentsCourseList[0].id").value("9"));

    mockMvc.perform(get("/studentsCourses/9/status"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.studentCourseId").value("9"))
        .andExpect(jsonPath("$.status").value("仮申込"));

    mockMvc.perform(put("/studentsCourses/9/status")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"status\":\"本申込\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.studentCourseId").value("9"))
        .andExpect(jsonPath("$.status").value("本申込"));
  }
}
