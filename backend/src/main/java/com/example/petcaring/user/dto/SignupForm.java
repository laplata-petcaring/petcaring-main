package com.example.petcaring.user.dto;

import com.example.petcaring.user.domain.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SignupForm {

    @NotBlank(message = "아이디는 필수 입력 사항입니다.")
    private String userid;

    @NotBlank(message = "이름은 필수 입력 사항입니다.")
    @Pattern(regexp = "^[가-힣a-zA-Z]+$", message = "이름은 한글 또는 영문만 가능합니다.")
    private String name;

    @NotBlank(message = "비밀번호는 필수 입력 사항입니다.")
    @Size(min = 8, message = "비밀번호는 최소 8자 이상이어야 합니다.")
    @Pattern(regexp = "(?=.*[a-zA-Z])(?=.*\\d).+", message = "비밀번호는 영문과 숫자를 포함해야 합니다.")
    private String password;

    @NotBlank(message = "이메일은 필수 입력 사항입니다.")
    @Email(message = "유효한 이메일을 입력해주세요.")
    private String email;

    @NotBlank(message = "휴대폰 번호는 필수 입력 사항입니다.")
    @Pattern(regexp = "^\\d{11}$", message = "휴대폰 번호는 11자리 숫자여야 합니다.")
    private String phone;

    @NotBlank(message = "닉네임은 필수 입력 사항입니다.")
    @Pattern(regexp = "^[가-힣a-zA-Z]+$", message = "닉네임은 한글 또는 영문만 가능합니다.")
    private String nickname;

    @NotBlank(message = "비밀번호 확인은 필수 입력 사항입니다.")
    private String confirmPassword;

    public static SignupForm toUserDTO(User userEntity) {
        SignupForm userDTO = new SignupForm();
        userDTO.setName(userEntity.getUserName());
        userDTO.setPassword(userEntity.getUserPw());
        userDTO.setEmail(userEntity.getUserEmail());
        userDTO.setPhone(userEntity.getUserTel());
        userDTO.setNickname(userEntity.getNickName());
        return userDTO;
    }

}
