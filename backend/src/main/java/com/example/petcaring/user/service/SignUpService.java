package com.example.petcaring.user.service;

import com.example.petcaring.user.domain.User;
import com.example.petcaring.user.dto.SignupForm;
import com.example.petcaring.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SignUpService {

    private final UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public SignUpService(BCryptPasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public void save(SignupForm userDTO) {
        User userEntity = User.toUserEntity(userDTO);
        // 1. dto -> entity 변환
        String encodedPassword = passwordEncoder.encode(userDTO.getPassword());  // 사용자 입력 비밀번호 인코딩
        userEntity.setUserPw(encodedPassword);  // 인코딩된 비밀번호를 엔티티에 설정
        System.out.println("User{id=" + userEntity.getUserId() + ", name='" + userEntity.getUserName() +
                "', email='" + userEntity.getUserEmail() + "'}");
        userRepository.save(userEntity);
        // repository의 save메서드 호출 (조건. entity객체를 넘겨줘야 함)
    }

    public SignupForm login(SignupForm userDTO) {
        /*
            1. 회원이 입력한 이메일로 DB에서 조회를 함
            2. DB에서 조회한 비밀번호와 사용자가 입력한 비밀번호가 일치하는지 판단
         */
        Optional<User> byUserId = userRepository.findByuserId(userDTO.getUserid());
        if (byUserId.isPresent()) {
            // 조회 결과가 있다(해당 이메일을 가진 회원 정보가 있다)
            User memberEntity = byUserId.get();
            if (memberEntity.getUserPw().equals(userDTO.getPassword())) {
                // 비밀번호 일치
                // entity -> dto 변환 후 리턴
                SignupForm dto = SignupForm.toUserDTO(memberEntity);
                return dto;
            } else {
                // 비밀번호 불일치(로그인실패)
                return null;
            }
        } else {
            // 조회 결과가 없다(해당 이메일을 가진 회원이 없다)
            return null;
        }
    }

    public List<SignupForm> findAll() {
        List<User> memberEntityList = userRepository.findAll();
        List<SignupForm> memberDTOList = new ArrayList<>();
        for (User memberEntity: memberEntityList) {
            memberDTOList.add(SignupForm.toUserDTO(memberEntity));
//            MemberDTO memberDTO = MemberDTO.toMemberDTO(memberEntity);
//            memberDTOList.add(memberDTO);
        }
        return memberDTOList;
    }

    public User findUserById(Integer userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다.");
        }
        return user.get();
    }

    public SignupForm findBy(Integer id) {
        Optional<User> optionalMemberEntity = userRepository.findById(id);
        if (optionalMemberEntity.isPresent()) {
            //MemberEntity memberEntity = optionalMemberEntity.get();
            //MemberDTO memberDTO = MemberDTO.toMemberDTO(memberEntity);
            //return memberDTO;
            return SignupForm.toUserDTO(optionalMemberEntity.get());
        } else {
            return null;
        }

    }

    public SignupForm updateForm(String userid) {
        Optional<User> optionalMemberEntity = userRepository.findByuserId(userid);
        if (optionalMemberEntity.isPresent()) {
            return SignupForm.toUserDTO(optionalMemberEntity.get());
        } else {
            return null;
        }
    }

    public void update(SignupForm memberDTO) {
        userRepository.save(User.toUpdateUserEntity(memberDTO));
    }

    public void deleteById(Integer id) {
        userRepository.deleteById(id);
    }

    public String idCheck(String userid) {
        Optional<User> byuserId = userRepository.findByuserId(userid);
        if (byuserId.isPresent()) {
            // 조회결과가 있다 -> 사용할 수 없다.
            return null;
        } else {
            // 조회결과가 없다 -> 사용할 수 있다.
            return "ok";
        }
    }

    public boolean phoneCheck(String phone) {
        Optional<User> byUserTel = userRepository.findByuserTel(phone);
        if (byUserTel.isPresent()) {
            // 조회결과가 있다 -> 사용할 수 없다.
            System.out.println("can't use");
            return true;
        } else {
            // 조회결과가 없다 -> 사용할 수 있다.
            return false;
        }
    }

    public boolean nicknameCheck(String nickname) {
        Optional<User> bynickName = userRepository.findBynickName(nickname);
        if (bynickName.isPresent()) {
            // 조회결과가 있다 -> 사용할 수 없다.
            System.out.println("can't use");
            return true;
        } else {
            // 조회결과가 없다 -> 사용할 수 있다.
            return false;
        }
    }

    public boolean emailCheck(String email) {
        Optional<User> byUserEmail = userRepository.findByuserEmail(email);
        if (byUserEmail.isPresent()) {
            // 조회결과가 있다 -> 사용할 수 없다.
            System.out.println("can't use");
            return true;
        } else {
            // 조회결과가 없다 -> 사용할 수 있다.
            return false;
        }
    }

}
