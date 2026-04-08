package com.project.util;

import com.project.model.User;
import org.springframework.stereotype.Component;

@Component
public class ValidationUtil {

    /**
     * Common validation logic could be extracted here.
     * With JSR-303/Spring Validation, basic validation happens via annotations.
     * This utility class can contain complex custom validation logic.
     */
    public boolean isPasswordComplex(String password) {
        if (password == null) {
            return false;
        }
        boolean hasUppercase = !password.equals(password.toLowerCase());
        boolean hasLowercase = !password.equals(password.toUpperCase());
        boolean hasDigit = password.matches(".*\\d.*");
        
        return hasUppercase && hasLowercase && hasDigit;
    }
    
    public String validateUser(User user) {
        if (!isPasswordComplex(user.getPassword())) {
            return "Password is too weak. Must contain uppercase, lowercase, and a digit.";
        }
        return "Valid";
    }
}
