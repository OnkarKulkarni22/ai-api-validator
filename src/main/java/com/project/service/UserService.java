package com.project.service;

import com.project.ai.AISuggestionService;
import com.project.model.User;
import com.project.repository.UserRepository;
import com.project.util.ValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final ValidationUtil validationUtil;
    private final AISuggestionService aiSuggestionService;
    private final UserRepository userRepository;

    public String validateAndRegisterUser(User user) {
        log.info("Validating user registration for: {}", user.getUsername());
        String validationResult = validationUtil.validateUser(user);
        String aiFeedback = aiSuggestionService.analyzeValidation(validationResult);
        
        if ("Valid".equals(validationResult)) {
            userRepository.save(user);
            log.info("User {} successfully registered.", user.getUsername());
            return "System Validation: SUCCESS. User Saved.\n" + aiFeedback;
        }
        
        log.warn("Validation failed for user {}: {}", user.getUsername(), validationResult);
        return "System Validation: FAILED. " + validationResult + "\n" + aiFeedback;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
