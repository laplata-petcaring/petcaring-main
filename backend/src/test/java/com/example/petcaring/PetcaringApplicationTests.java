package com.example.petcaring;

import com.example.petcaring.QA.domain.Question;
import com.example.petcaring.QA.repository.QuestionRepository;
import com.example.petcaring.user.service.SignUpService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = "classpath:application.yml")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PetcaringApplicationTests {

    @Autowired
    private QuestionRepository questionRepository;

    // @Test
    // @DisplayName("데이터 저장")
    // public void questionSave(){
    //     Question q1 = new Question();
    //     q1.setCategoryKey(1);
    //     q1.setTitle("강아지 산책시간은 어느정도가 적당한가요?");
    //     q1.setContent("말티즈 하루 산책시간 알려주세요!");
    //     //insert 쿼리 실행
    //     this.questionRepository.save(q1);
    // }

    @Autowired
    private MockMvc mockMvc;  // MockMvc를 자동으로 주입

    @Autowired
    private SignUpService signUpService;  // 실제 서비스 (모킹 없이 실제 서비스를 사용할 수 있습니다.)

    @Autowired
    private ObjectMapper objectMapper;

//    @Test
//    public void testSignUp() throws Exception {
//        // given: 회원가입 폼 데이터 준비
//        SignupForm signupForm = new SignupForm();
//        signupForm.setName("testUser");
//        signupForm.setUserid("qwer");
//        signupForm.setNickname("testUser");
//        signupForm.setPhone("12345167890");
//        signupForm.setEmail("test@example.com");
//        signupForm.setPassword("pass1234");
//
//        // when: POST 요청을 보내고 결과 확인
//        mockMvc.perform(post("/users/sign_up")
//                        .param("name", signupForm.getUserName())
//                        .param("userid", signupForm.getUserid())
//                        .param("nickname", signupForm.getNickname())
//                        .param("phone", signupForm.getPhone())
//                        .param("email", signupForm.getEmail())
//                        .param("password", signupForm.getPassword())
//                        .param("action", "save"))  // action 파라미터 전달
//                .andExpect(status().is3xxRedirection())  // 리다이렉트 상태 확인
//                .andExpect(header().string("Location", containsString("main")));  // Location 헤더 확인
//    }

//    @Test
//    public void testRegisterUser_Success() throws Exception {
//        // SignupForm 객체 생성
//        SignupForm signupForm = new SignupForm();
//        signupForm.setName("testUser");
//        signupForm.setUserid("qwer");
//        signupForm.setNickname("testUser");
//        signupForm.setPhone("12345167890");
//        signupForm.setEmail("test@example.com");
//        signupForm.setPassword("pass1234");
//        signupForm.setConfirmPassword("pass1234");
//
//        // SignupForm을 JSON으로 변환
//        String jsonContent = objectMapper.writeValueAsString(signupForm);
//
//        // 요청 전송
//        mockMvc.perform(MockMvcRequestBuilders.post("/api/register")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(jsonContent))
//                .andExpect(status().isOk())  // HTTP 200 응답
//                .andExpect(content().string("User registered successfully"));
//    }


//    @Test
//    public void testRegisterUser_Fail_ValidationError() throws Exception {
//        // 유효하지 않은 데이터 (비밀번호 불일치)
//        SignupForm signupForm = new SignupForm();
//        signupForm.setName("testUser");
//        signupForm.setUserid("qwer");
//        signupForm.setNickname("testUser");
//        signupForm.setPhone("12345167892");
//        signupForm.setEmail("qwert@stgr.cdat");
//        signupForm.setPassword("pass1234");
//        signupForm.setConfirmPassword("pass1234");
//        String jsonContent = objectMapper.writeValueAsString(signupForm);
//        // 요청 전송
//        mockMvc.perform(MockMvcRequestBuilders.post("/api/register")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(jsonContent))
//                .andExpect(status().isBadRequest())  // HTTP 400 응답
//                .andExpect(content().string("이미 등록된 이메일입니다."));  // 예외 메시지 확인
//    }
}