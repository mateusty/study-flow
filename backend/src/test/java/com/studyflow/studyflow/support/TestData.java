package com.studyflow.studyflow.support;

import com.studyflow.studyflow.entities.StudySession;
import com.studyflow.studyflow.entities.User;
import com.studyflow.studyflow.enums.StudySessionStatus;
import com.studyflow.studyflow.model.StudySessionRequest;
import com.studyflow.studyflow.model.UserLoginDTO;
import com.studyflow.studyflow.model.UserRegisterDTO;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class TestData {

    public static final String PASSWORD_HASH =
            "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5BUQHgz1YzS8WAJ1G6K9nS0xC7pOe";

    public static UserRegisterDTO validUserRegister() {
        UserRegisterDTO user = new UserRegisterDTO();
        user.setEmail("johndoe@email.com");
        user.setName("John Doe");
        user.setPassword("123123");
        return user;
    }

    public static UserLoginDTO validUserLogin() {
        UserLoginDTO user = new UserLoginDTO();
        user.setEmail("johndoe@email.com");
        user.setPassword("123123");
        return user;
    }

    public static User validUser() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setName("John Doe");
        user.setEmail("johndoe@email.com");
        user.setPassword(PASSWORD_HASH);
        user.setRoles(List.of("USER"));
        return user;
    }

    public static StudySessionRequest validRequest() {
        StudySessionRequest request = new StudySessionRequest();
        request.setSubject("Japanese");
        request.setTopic("Hiragana");
        request.setActivity("Reading");
        request.setStartedAt(Instant.parse("2026-01-01T10:00:00Z"));
        request.setFinishedAt(Instant.parse("2026-01-01T11:00:00Z"));
        request.setStatus(StudySessionStatus.COMPLETED);
        return request;
    }

    public static StudySession validSession() {
        StudySession session = new StudySession();
        session.setId(UUID.randomUUID());
        session.setUser(validUser());
        session.setSubject("Japanese");
        session.setTopic("Hiragana");
        session.setActivity("Reading");
        session.setStartedAt(Instant.parse("2026-01-01T10:00:00Z"));
        session.setFinishedAt(Instant.parse("2026-01-01T11:00:00Z"));
        session.setStatus(StudySessionStatus.COMPLETED);
        return session;
    }
}
