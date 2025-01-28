package com.example.petcaring;

import com.example.petcaring.user.dto.SignupForm;
import com.example.petcaring.user.service.SignUpService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PetcaringApplicationTests {

    @Autowired
    private MockMvc mockMvc;  // MockMvc를 자동으로 주입

    @Autowired
    private SignUpService signUpService;  // 실제 서비스 (모킹 없이 실제 서비스를 사용할 수 있습니다.)

    @Test
    public void testSignUp() throws Exception {
        // given: 회원가입 폼 데이터 준비
        SignupForm signupForm = new SignupForm();
        signupForm.setName("testUser");
        signupForm.setUserid("qwer");
        signupForm.setNickname("testUser");
        signupForm.setPhone("12345167890");
        signupForm.setEmail("test@example.com");
        signupForm.setPassword("pass1234");

        // when: POST 요청을 보내고 결과 확인
        mockMvc.perform(post("/users/sign_up")
                        .param("name", signupForm.getName())
                        .param("userid", signupForm.getUserid())
                        .param("nickname", signupForm.getNickname())
                        .param("phone", signupForm.getPhone())
                        .param("email", signupForm.getEmail())
                        .param("password", signupForm.getPassword())
                        .param("action", "save"))  // action 파라미터 전달
                .andExpect(status().is3xxRedirection())  // 리다이렉트 상태 확인
                .andExpect(header().string("Location", containsString("main")));  // Location 헤더 확인
    }

}
