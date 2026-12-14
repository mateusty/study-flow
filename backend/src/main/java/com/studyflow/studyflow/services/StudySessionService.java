package com.studyflow.studyflow.services;

import com.studyflow.studyflow.entities.StudySession;
import com.studyflow.studyflow.entities.User;
import com.studyflow.studyflow.exceptions.NonPermittedUserException;
import com.studyflow.studyflow.exceptions.NotFoundException;
import com.studyflow.studyflow.model.StudySessionRequest;
import com.studyflow.studyflow.model.StudySessionResponse;
import com.studyflow.studyflow.repositories.StudySessionRepository;
import com.studyflow.studyflow.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
public class StudySessionService {

    private StudySessionRepository studySessionRepository;
    private UserRepository userRepository;

    @Transactional
    public StudySessionResponse postStudySession(StudySessionRequest request, UUID userId) {

        User dbUser = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Não existe usuário com o id informado"));

        StudySession session = StudySession.builder()
                .user(dbUser)
                .subject(request.getSubject())
                .topic(request.getTopic())
                .activity(request.getActivity())
                .startedAt(request.getStartedAt())
                .finishedAt(request.getFinishedAt())
                .status(request.getStatus())
                .notes(request.getNotes())
                .build();
        return new StudySessionResponse(studySessionRepository.save(session));
    }

    @Transactional
    public void putStudySession(StudySessionRequest request, UUID id, UUID userId) {

        StudySession session = studySessionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Usuário informado não tem session com id informado"));

        session.setSubject(request.getSubject());
        session.setTopic(request.getTopic());
        session.setActivity(request.getActivity());
        session.setStartedAt(request.getStartedAt());
        session.setFinishedAt(request.getFinishedAt());
        session.setStatus(request.getStatus());
        session.setNotes(request.getNotes());
    }

    public void deleteStudySession(UUID id, UUID userId) {
        StudySession dbSession = studySessionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Não existe study session com as informações informadas"));

        studySessionRepository.deleteById(id);
    }

    public List<StudySessionResponse> getStudySessions(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Não existe usuário com as informações informadas"));

        return studySessionRepository.findAllByUserId(userId).stream()
                .map(StudySessionResponse::new)
                .toList();
    }
}
