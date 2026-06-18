package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.AppUser;
import bg.kaloyan.pcpartpicker.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(String email, String password, String displayName) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        AppUser user = new AppUser(
                email.trim().toLowerCase(),
                passwordEncoder.encode(password),
                displayName != null && !displayName.isBlank() ? displayName.trim() : email.substring(0, email.indexOf('@'))
        );
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AppUser findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }
}
