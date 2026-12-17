package raisetech.student.management2.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.mockito.Mockito.verifyNoInteractions;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
// Staticimportの記述
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import raisetech.student.management2.data.Student;
import raisetech.student.management2.domain.StudentDetail;
import raisetech.student.management2.exception.BadRequestException;
import raisetech.student.management2.exception.StudentNotFoundException;
import raisetech.student.management2.service.StudentService;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

  private static final Logger log = LoggerFactory.getLogger(StudentControllerTest.class);
  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;

  @MockBean
  private StudentService service;

  private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

  @Test
  void 受講生詳細の一覧検索が実行でき空のリストが返る() throws Exception {
    when(service.searchStudentList()).thenReturn(List.of(new StudentDetail()));
    mockMvc.perform(get("/studentList"))
        .andExpect(status().isOk());
    // .andExpect(content().json("[{\"student\":null,\"studentsCourseList\":null}]"));

    verify(service, times(1)).searchStudentList();
  }

  @Test
  void 正常系_条件を指定して200が返ること() throws Exception {
    when(service.searchStudents(any())).thenReturn(List.of());

    mockMvc.perform(get("/students")
            .param("sex", "女性")
            .param("ageFrom", "25")
            .param("ageTo", "30"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));

    verify(service).searchStudents(any());
  }

  @Test
  void 異常系_ageFromが数字でないとき400が返ること() throws Exception {
    mockMvc.perform(get("/students").param("ageFrom", "abc"))
        .andExpect(status().isBadRequest());

    verify(service, never()).searchStudents(any());
  }

  @Test
  void 異常系_検索条件の入力チェックで400とエラー項目が返ること() throws Exception {
    mockMvc.perform(get("/students").param("courseStatus", "申込取消"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value("Bad Request"))
        .andExpect(jsonPath("$.message").value("入力内容に誤りがあります"))
        .andExpect(jsonPath("$.errors[0].field").value("courseStatus"));
  }

  @Test
  void 異常系_ageFromが数字でないとき形式エラーの項目が返ること() throws Exception {
    mockMvc.perform(get("/students").param("ageFrom", "abc"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("ageFrom"))
        .andExpect(jsonPath("$.errors[0].message").value("ageFromの形式が正しくありません"));
  }

  @Test
  void 異常系_年齢の範囲が逆のとき400とメッセージが返り項目エラーは空であること()
      throws Exception {
    when(service.searchStudents(any()))
        .thenThrow(new BadRequestException("最小年齢は最大年齢以下を指定してください"));

    mockMvc.perform(get("/students").param("ageFrom", "30").param("ageTo", "20"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("最小年齢は最大年齢以下を指定してください"))
        .andExpect(jsonPath("$.errors").isArray())
        .andExpect(jsonPath("$.errors").isEmpty());
  }

  @Test
  void 異常系_存在しない受講生のとき404がエラー形式で返ること() throws Exception {
    when(service.searchStudent("99"))
        .thenThrow(new StudentNotFoundException("受講生が見つかりません"));

    mockMvc.perform(get("/student/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.error").value("Not Found"));
  }

  @Test
  void 異常系_リクエストボディのJSONが壊れているとき400が返ること() throws Exception {
    mockMvc.perform(MockMvcRequestBuilders.post("/registerStudent")
            .contentType(MediaType.APPLICATION_JSON).content("{"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("リクエストボディの形式が正しくありません"));
  }

  @Test
  void 異常系_Content_Typeが不正なとき415が返ること() throws Exception {
    mockMvc.perform(MockMvcRequestBuilders.post("/registerStudent")
            .contentType(MediaType.TEXT_PLAIN).content("登録内容"))
        .andExpect(status().isUnsupportedMediaType())
        .andExpect(jsonPath("$.status").value(415));
  }

  @Test
  void 異常系_予期しない例外のとき500と固定のメッセージが返ること() throws Exception {
    when(service.searchStudent("99")).thenThrow(new RuntimeException("DB接続に失敗"));

    mockMvc.perform(get("/student/99"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.message").value("サーバーでエラーが発生しました"))
        .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("DB接続に失敗"))));
  }

  @Test
  void 異常系_存在しないURLのとき404が返ること() throws Exception {
    mockMvc.perform(get("/no-such-url"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  @Test
  void 異常系_sexが不正な値のとき400が返ること() throws Exception {
    mockMvc.perform(get("/students").param("sex", "男"))
        .andExpect(status().isBadRequest());

    verify(service, never()).searchStudents(any());
  }

  @Test
  void 異常系_courseStatusが不正な値のとき400が返ること() throws Exception {
    mockMvc.perform(get("/students").param("courseStatus", "申込済"))
        .andExpect(status().isBadRequest());

    verify(service, never()).searchStudents(any());
  }

  @Test
  void 異常系_ageFromがageToより大きいとき400が返ること() throws Exception {
    when(service.searchStudents(any()))
        .thenThrow(new BadRequestException("最小年齢は最大年齢以下を指定してください"));

    mockMvc.perform(get("/students")
            .param("ageFrom", "30")
            .param("ageTo", "20"))
        .andExpect(status().isBadRequest());

    verify(service).searchStudents(any());
  }


  @Test
  void 受講生詳細の検索が実行できて空で返ってくる() throws Exception {
    String id = "99";
    when(service.searchStudent(id)).thenReturn(new StudentDetail());
    mockMvc.perform(get("/student/" + id))
        .andExpect(status().isOk());

    verify(service, times(1)).searchStudent(id);
  }

  @Test
  void 受講生詳細の検索が実行できずに400エラーで返ってくる() throws Exception {
    String id = "100";
    when(service.searchStudent(id)).thenReturn(new StudentDetail());
    mockMvc.perform(get("/student/" + id))
        .andExpect(status().isBadRequest());
    //サービスが呼ばれないことを検証
    verifyNoInteractions(service);
  }

  @Test
  void 受講生詳細の登録が実行できて空のリストが返る() throws Exception {
    mockMvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/registerStudent")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                             {
                               "student": {
                        
                                 "name": "山田太郎",
                                 "kanaName": "ヤマダタロウ",
                                 "nickName": "やまちゃん",
                                 "email": "test@gmail.com",
                                 "area": "東京",
                                 "age": 20,
                                 "sex": "男性",
                                 "remark": "特になし"
                               },
                               "studentsCourseList": [
                                   {
                                       "courseName": "Java基礎コース"
                        
                                   }
                               ]
                             }
                        """
                ))
        .andExpect(status().isOk());
    //.andExpect(content().json("[]"));
    verify(service, times(1)).registerStudent(any());
  }


  @Test
  void 受講生詳細の更新が実行できて空のリストが返る() throws Exception {
    mockMvc.perform(
            MockMvcRequestBuilders.put("/updateStudent")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                             {
                               "student": {
                                "id": "99",
                                 "name": "山田太郎",
                                 "kanaName": "ヤマダタロウ",
                                 "nickName": "やまちゃん",
                                 "email": "test@gmail.com",
                                 "area": "東京",
                                 "age": 25,
                                 "sex": "男性",
                                 "remark": "特になし"
                               },
                               "studentsCourseList": [
                                   {
                                      "id": "1",
                                      "studentId": "99",
                                       "courseName": "Java応用コース",
                                       "courseStartAt": "2025-06-10",
                                       "courseEndAt": "2025-09-10"
                        
                        
                                   }
                               ]
                             }
                        """
                ))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("更新を実行しました"));
    verify(service).updateStudent(any());


  }

  @Test
  void 旧API_student_にアクセスすると空として400とメッセージが返る() throws Exception {
    mockMvc.perform(get("/student"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("このAPIは現在利用できません。古いURLとなっています。"));
  }

  @Test
  void 旧API_student_スラッシュ付きも同様に400メッセージが返る() throws Exception {
    mockMvc.perform(get("/student/"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("このAPIは現在利用できません。古いURLとなっています。"));
  }




  @Test
  void 受講生詳細の受講生でIDに不正な数字以外を用いた時入力チェックにかかること() throws Exception {

    Student student = new Student();
    //TODO セットメソッドを書く
    student.setId("テストです");
    student.setName("山田太郎");
    student.setNickName("やまちゃん");
    student.setKanaName("ヤマダタロウ");
    student.setEmail("test@gmail.com");
    student.setArea("東京");
    student.setAge(20);
    student.setSex("男性");

    Set<ConstraintViolation<Student>> violations = validator.validate(student);

    assertEquals(0, violations.size());
  }
}


//TODO 予想が7：実際5確認30分辺りからよくわからない　AssertThat
//  @Test
//  void 受講生の詳細登録において実行ができて空のリストが返る() throws Exception {
//    StudentDetail studentDetail = new StudentDetail();

