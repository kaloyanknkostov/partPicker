package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.AppUser;
import bg.kaloyan.pcpartpicker.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private static final int MAX_EMAIL_LENGTH = 254;
    private static final int MAX_DISPLAY_NAME_LENGTH = 120;
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final java.util.regex.Pattern EMAIL_PATTERN = java.util.regex.Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(String email, String password, String displayName) {
        String cleanEmail = validateEmail(email);
        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new IllegalArgumentException("Email already registered");
        }
        validatePassword(password);
        String cleanDisplayName = cleanDisplayName(displayName, cleanEmail);
        AppUser user = new AppUser(
                cleanEmail,
                passwordEncoder.encode(password),
                cleanDisplayName
        );
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AppUser findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }

    private String validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        String cleanEmail = email.trim().toLowerCase();
        if (cleanEmail.length() > MAX_EMAIL_LENGTH || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException("Invalid email address");
        }
        return cleanEmail;
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
    }

    private String cleanDisplayName(String displayName, String email) {
        String cleanDisplayName = displayName != null && !displayName.isBlank()
                ? displayName.trim()
                : email.substring(0, email.indexOf('@'));
        if (cleanDisplayName.length() > MAX_DISPLAY_NAME_LENGTH) {
            throw new IllegalArgumentException("Display name must be " + MAX_DISPLAY_NAME_LENGTH + " characters or fewer");
        }
        return cleanDisplayName;
    }
}
