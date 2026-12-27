package com.studyflow.studyflow.controllers;

import com.jayway.jsonpath.JsonPath;
import com.studyflow.studyflow.model.TokenResponse;
import com.studyflow.studyflow.model.UserLoginDTO;
import com.studyflow.studyflow.model.UserRegisterDTO;
import com.studyflow.studyflow.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static com.studyflow.studyflow.support.TestData.validUserLogin;
import static com.studyflow.studyflow.support.TestData.validUserRegister;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserControllerTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    private String loginJson(String email, String password) {
        return """
            {
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);
    }

    @Test
    void shouldRegisterUser() throws Exception {
        UserRegisterDTO userRegisterDTO = validUserRegister();
        String request = """
                {
                    "name": "%s",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(userRegisterDTO.getName(), userRegisterDTO.getEmail(), userRegisterDTO.getPassword());

        mockMvc.perform(post("/auth/register")
                .contentType(APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated());

        assertThat(userRepository.findByEmail(userRegisterDTO.getEmail()))
                .isPresent();
    }

    @Test
    void shouldReturnConflictWhenRegisterTwice() throws Exception {
        UserRegisterDTO userRegisterDTO = validUserRegister();
        String request = """
                {
                    "name": "%s",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(userRegisterDTO.getName(), userRegisterDTO.getEmail(), userRegisterDTO.getPassword());

        mockMvc.perform(post("/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        // Calling register again to force conflict
        mockMvc.perform(post("/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Email já cadastrado"));

        assertThat(userRepository.findByEmail(userRegisterDTO.getEmail()))
                .isPresent();

        // Do the same as verify when mocking
        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void ShouldLoginUser() throws Exception {
        // Arrange
        UserRegisterDTO userRegisterDTO = validUserRegister();
        String registerRequest = """
                {
                    "name": "%s",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(userRegisterDTO.getName(), userRegisterDTO.getEmail(), userRegisterDTO.getPassword());

        UserLoginDTO userLoginDTO = validUserLogin();
        String loginRequest = loginJson(userLoginDTO.getEmail(), userLoginDTO.getPassword());

        mockMvc.perform(post("/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(registerRequest));

        // Act


        MvcResult result = mockMvc.perform(post("/auth/login")
                .contentType(APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        // Assert
        String json = result.getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.token");

        mockMvc.perform(get("/study-sessions"))
            .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/study-sessions")
                        .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void shouldReturnSameMessageForIncorrectCredentials() throws Exception {
        // Arrange
        UserRegisterDTO userRegisterDTO = validUserRegister();
        String registerRequest = """
                {
                    "name": "%s",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(userRegisterDTO.getName(), userRegisterDTO.getEmail(), userRegisterDTO.getPassword());

        UserLoginDTO userLoginDTO = validUserLogin();

        String wrongEmailLoginRequest = loginJson("anyemail@email.com", userLoginDTO.getPassword());

        String wrongPasswordLoginRequest = loginJson(userLoginDTO.getEmail(), "anypassword");

        mockMvc.perform(post("/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(registerRequest));

        // Act

        MvcResult wrongPassword = mockMvc.perform(post("/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(wrongPasswordLoginRequest))
                .andExpect(status().isUnauthorized())
                .andReturn();

        MvcResult wrongEmail = mockMvc.perform(post("/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(wrongEmailLoginRequest))
                .andExpect(status().isUnauthorized())
                .andReturn();

        // Assert

        String wrongPasswordMessage = JsonPath.read(wrongPassword.getResponse().getContentAsString(), "$.error");
        String wrongEmailMessage = JsonPath.read(wrongEmail.getResponse().getContentAsString(), "$.error");

        assertThat(wrongPasswordMessage).isEqualTo(wrongEmailMessage);
    }
}
