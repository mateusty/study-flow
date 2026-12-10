package com.studyflow.studyflow.service;

import com.studyflow.studyflow.entities.User;
import com.studyflow.studyflow.model.UserRegisterDTO;
import com.studyflow.studyflow.repositories.UserRepository;
import com.studyflow.studyflow.services.JwtService;
import com.studyflow.studyflow.services.UserService;
import com.studyflow.studyflow.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static com.studyflow.studyflow.support.TestData.validUserRegister;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;


    @Test
    @DisplayName("Register users with encoded password and role USER")
    void shouldRegisterUserWithEncodedPasswordAndRoleUser() {
        UserRegisterDTO request = validUserRegister();
        when(userRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn(TestData.PASSWORD_HASH);

        userService.registerUser(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getName()).isEqualTo(request.getName());
        assertThat(saved.getEmail()).isEqualTo(request.getEmail());
        assertThat(saved.getPassword()).isEqualTo(TestData.PASSWORD_HASH)
                .isNotEqualTo(request.getPassword());
        assertThat(saved.getRoles()).containsExactly("USER");
    }
}
