package com.studyflow.studyflow.service;

import com.studyflow.studyflow.entities.StudySession;
import com.studyflow.studyflow.entities.User;
import com.studyflow.studyflow.enums.StudySessionStatus;
import com.studyflow.studyflow.exceptions.NotFoundException;
import com.studyflow.studyflow.model.StudySessionRequest;
import com.studyflow.studyflow.model.StudySessionResponse;
import com.studyflow.studyflow.repositories.StudySessionRepository;
import com.studyflow.studyflow.repositories.UserRepository;
import com.studyflow.studyflow.services.StudySessionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.studyflow.studyflow.support.TestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StudySessionServiceTest {

    @Mock
    private StudySessionRepository studySessionRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private StudySessionService studySessionService;

    @Test
    @DisplayName("Should accept post when valid request")
    void shouldAcceptPostWhenValidRequest() {
        User user = validUser();
        StudySessionRequest request = validRequest();

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(studySessionRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        StudySessionResponse response = studySessionService.postStudySession(request, user.getId());

        ArgumentCaptor<StudySession> captor = ArgumentCaptor.forClass(StudySession.class);
        verify(studySessionRepository).save(captor.capture());
        StudySession saved = captor.getValue();

        assertThat(saved.getUser().getId()).isEqualTo(user.getId());
        assertThat(response.getTopic()).isEqualTo(request.getTopic());
        assertThat(response.getSubject()).isEqualTo(request.getSubject());
        assertThat(response.getActivity()).isEqualTo(request.getActivity());
    }

    @Test
    @DisplayName("Should reject post when does not find user by Id")
    void shouldRejectPostWhenDoesntFindUserById() {
        User user = validUser();
        StudySessionRequest request = validRequest();

        when(userRepository.findById(user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studySessionService.postStudySession(request, user.getId()))
                .isInstanceOf(NotFoundException.class);
        verify(studySessionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should accept put when valid request")
    void shouldAcceptPutWhenValidRequest() {
        UUID sessionId = UUID.randomUUID();
        StudySessionRequest request = validRequest();
        User user = validUser();

        StudySession session = new StudySession();
        session.setId(sessionId);
        session.setSubject("Portuguese");
        session.setTopic("Verbs");
        session.setActivity("Annotation");

        when(studySessionRepository.findByIdAndUserId(sessionId, user.getId())).thenReturn(Optional.of(session));

        studySessionService.putStudySession(request, sessionId, user.getId());

        // Object is altered through reference, thus, it doesn't need a captor
        assertThat(session.getSubject()).isEqualTo(request.getSubject());
        assertThat(session.getTopic()).isEqualTo(request.getTopic());
        assertThat(session.getActivity()).isEqualTo(request.getActivity());
    }

    @Test
    @DisplayName("Should reject put when userId doesn't exist")
    void shouldRejectPutWhenUserIdDoesNotExist() {
        UUID sessionId = UUID.randomUUID();
        StudySessionRequest request = validRequest();
        User user = validUser();

        StudySession session = new StudySession();
        session.setId(sessionId);
        session.setSubject("Portuguese");
        session.setTopic("Verbs");
        session.setActivity("Annotation");

        when(studySessionRepository.findByIdAndUserId(sessionId, user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studySessionService.putStudySession(request, sessionId, user.getId()))
                .isInstanceOf(NotFoundException.class);
        assertThat(session.getSubject()).isNotEqualTo(request.getSubject());
        assertThat(session.getTopic()).isNotEqualTo(request.getTopic());
        assertThat(session.getActivity()).isNotEqualTo(request.getActivity());
    }

    @Test
    @DisplayName("Should accept delete when request is valid")
    void shouldAcceptDeleteWhenRequestIsValid() {
        UUID sessionId = UUID.randomUUID();
        User user = validUser();

        when(studySessionRepository.findByIdAndUserId(sessionId, user.getId())).thenReturn(Optional.of(new StudySession()));

        studySessionService.deleteStudySession(sessionId, user.getId());

        verify(studySessionRepository, atLeastOnce()).deleteById(any());
    }

    @Test
    @DisplayName("Should reject delete when sessionId or userId doesn't exist")
    void shouldRejectDeleteWhenSessionIdOrUserIdDoesNotExist() {
        UUID sessionId = UUID.randomUUID();
        User user = validUser();

        when(studySessionRepository.findByIdAndUserId(sessionId, user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studySessionService.deleteStudySession(sessionId, user.getId()))
                .isInstanceOf(NotFoundException.class);

        verify(studySessionRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should return list of sessions of user when valid")
    void shouldAcceptGetWhenUserIsValid() {
        StudySession session = validSession();
        User user = validUser();

        when(userRepository.findById(any())).thenReturn(Optional.of(user));
        when(studySessionRepository.findAllByUserId(user.getId())).thenReturn(List.of(session));

        List<StudySessionResponse> response = studySessionService.getStudySessions(user.getId());

        assertThat(response).containsExactly(new StudySessionResponse(session));
        verify(studySessionRepository, atLeastOnce()).findAllByUserId(any());
    }

    @Test
    @DisplayName("Should reject get when user not found")
    void shouldRejectGetWhenUserNotFound() {
        StudySession session = validSession();
        User user = validUser();

        when(userRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studySessionService.getStudySessions(user.getId()))
                .isInstanceOf(NotFoundException.class);
        verify(studySessionRepository, never()).findAllByUserId(any());
    }
}
