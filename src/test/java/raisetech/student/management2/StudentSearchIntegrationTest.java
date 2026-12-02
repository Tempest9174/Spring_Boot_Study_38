package raisetech.student.management2;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:student-search;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
@AutoConfigureMockMvc
@Sql(scripts = {"/repository-schema.sql", "/repository-data.sql"})
class StudentSearchIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void 正常系_性別と年齢範囲で検索すると該当する2名が返ること() throws Exception {
    mockMvc.perform(get("/students")
            .param("sex", "女性")
            .param("ageFrom", "25")
            .param("ageTo", "30"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[*].student.name",
            containsInAnyOrder("佐藤花子", "高橋美咲")));
  }

  @Test
  void 正常系_名前にパーセントを指定すると0件になること() throws Exception {
    mockMvc.perform(get("/students").param("name", "%"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
  }
}
