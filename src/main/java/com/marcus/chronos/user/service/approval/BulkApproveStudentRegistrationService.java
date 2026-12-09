package com.marcus.chronos.user.service.approval;

import com.marcus.chronos.user.dto.request.BulkApproveUserRequest;
import com.marcus.chronos.user.dto.response.BulkApproveUserResponse;
import com.marcus.chronos.user.entity.User;
import com.marcus.chronos.user.enums.UserRole;
import com.marcus.chronos.user.enums.UserStatus;
import com.marcus.chronos.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkApproveStudentRegistrationService {

    private final UserRepository userRepository;
    private final StudentApprover studentApprover;

    @Transactional
    public BulkApproveUserResponse approve(BulkApproveUserRequest request) {
        List<String> ras = request.ras().stream().map(String::strip).distinct().toList();
        Map<String, User> students = userRepository.findByRaIn(ras).stream()
                .filter(user -> user.getRole() == UserRole.ESTUDANTE)
                .collect(Collectors.toMap(User::getRa, Function.identity()));

        List<String> approved = new ArrayList<>();
        List<String> notFound = new ArrayList<>();
        List<String> alreadyProcessed = new ArrayList<>();
        for (String ra : ras) {
            User student = students.get(ra);
            if (student == null) {
                notFound.add(ra);
            } else if (student.getStatus() != UserStatus.PENDENTE) {
                alreadyProcessed.add(ra);
            } else {
                studentApprover.approve(student);
                approved.add(ra);
            }
        }
        String message = approved.size() == 1 ? "1 cadastro aprovado" : approved.size() + " cadastros aprovados";
        return new BulkApproveUserResponse(message, approved.size(), approved, notFound, alreadyProcessed);
    }
}
