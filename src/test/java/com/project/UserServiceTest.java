package com.project;

import com.project.ai.AISuggestionService;
import com.project.model.User;
import com.project.repository.UserRepository;
import com.project.service.UserService;
import com.project.util.ValidationUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private ValidationUtil validationUtil;

    @Mock
    private AISuggestionService aiSuggestionService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    public void testValidateAndRegisterUser_Success() {
        User user = new User(1L, "testUser", "test@test.com", "Password123!");
        
        when(validationUtil.validateUser(user)).thenReturn("Valid");
        when(aiSuggestionService.analyzeValidation("Valid")).thenReturn("AI Analysis: Perfect");
        when(userRepository.save(any(User.class))).thenReturn(user);

        String result = userService.validateAndRegisterUser(user);

        assertTrue(result.contains("System Validation: SUCCESS"));
        assertTrue(result.contains("AI Analysis: Perfect"));
        verify(userRepository, times(1)).save(user);
    }

    @Test
    public void testValidateAndRegisterUser_Failure() {
        User user = new User(1L, "te", "invalid-email", "pass");
        
        when(validationUtil.validateUser(user)).thenReturn("Invalid credentials");
        when(aiSuggestionService.analyzeValidation("Invalid credentials")).thenReturn("AI Suggestion: Fix it");

        String result = userService.validateAndRegisterUser(user);

        assertTrue(result.contains("System Validation: FAILED"));
        assertTrue(result.contains("AI Suggestion: Fix it"));
        verify(userRepository, never()).save(any(User.class));
    }
}
