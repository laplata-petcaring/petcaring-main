package com.example.petcaring.user.dto;

import com.example.petcaring.user.domain.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class CustomUserDetails implements UserDetails {
    private User user;
    private List<GrantedAuthority> authorities;

    public CustomUserDetails(User user, boolean isAdmin) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        this.user = user;

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        this.user = user;

        // 로그인된 사용자가 관리자일 경우 관리자 권한 부여
        this.authorities = isAdmin ?
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")) :
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public void setName(String name){
        user.setUserName(name);
    }
    public String getName() {
        return user.getUserName();
    }

    @Override
    public String getPassword() {
        return user.getUserPw();
    }

    @Override
    public String getUsername() {
        return user.getUserId();
    }

    public String getNickname() {
        return user.getNickName();
    }
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
