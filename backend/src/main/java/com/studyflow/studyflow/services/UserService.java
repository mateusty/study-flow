package com.studyflow.studyflow.services;

import com.studyflow.studyflow.entities.User;
import com.studyflow.studyflow.exceptions.IncorrectCredentialsException;
import com.studyflow.studyflow.exceptions.NotFoundException;
import com.studyflow.studyflow.model.SendWelcomeEmailPayload;
import com.studyflow.studyflow.model.UserLoginDTO;
import com.studyflow.studyflow.model.UserRegisterDTO;
import com.studyflow.studyflow.model.UserResponseDTO;
import com.studyflow.studyflow.repositories.UserRepository;
import com.studyflow.studyflow.security.AuthenticatedUser;
import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class UserService {

    private PasswordEncoder passwordEncoder;
    private N8nService n8nService;
    private UserRepository userRepository;
    private JwtService jwtService;

    public void registerUser(UserRegisterDTO user) {
        User newUser = new User();
        String hashedPassword = hashPassword(user.getPassword());

        newUser.setName(user.getName());
        newUser.setEmail(user.getEmail());
        newUser.setPassword(hashedPassword);
        newUser.setRoles(List.of("USER"));
        userRepository.save(newUser);

        n8nService.sendWelcomeEmail(
                new SendWelcomeEmailPayload(
                        user.getEmail(),
                        user.getName()
                )
        );
    }

    public String loginUser(UserLoginDTO user) {
        Optional<User> dbUserOptional = userRepository.findByEmail(user.getEmail());

        if(dbUserOptional.isEmpty() || !doPasswordMatch(user.getPassword(), dbUserOptional.get().getPassword())) {
            throw new IncorrectCredentialsException("Credenciais incorretas");
        }

        User dbUser = dbUserOptional.get();

        Collection<GrantedAuthority> authorities = dbUser.getRoles()
                .stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        AuthenticatedUser authUser = new AuthenticatedUser(dbUser.getId(), dbUser.getEmail(), authorities);
        return jwtService.generateToken(authUser);
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponseDTO::new)
                .toList();
    }

    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    public boolean doPasswordMatch(String password, String hashedPassword) {
        return passwordEncoder.matches(password, hashedPassword);
    }
}
