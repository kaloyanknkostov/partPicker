package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.AppUser;
import bg.kaloyan.pcpartpicker.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private final AppUserRepository userRepository = Mockito.mock(AppUserRepository.class);
    private final PasswordEncoder passwordEncoder = Mockito.mock(PasswordEncoder.class);
    private final UserService userService = new UserService(userRepository, passwordEncoder);

    @Test
    void registersNewUserSuccessfully() {
        String email = "test@example.com";
        String password = "password123";
        String displayName = "Test User";

        when(userRepository.existsByEmailIgnoreCase(email)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn("encodedPassword");
        when(userRepository.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AppUser registered = userService.register(email, password, displayName);

        assertThat(registered).isNotNull();
        assertThat(registered.getEmail()).isEqualTo("test@example.com");
        assertThat(registered.getPassword()).isEqualTo("encodedPassword");
        assertThat(registered.getDisplayName()).isEqualTo("Test User");
    }

    @Test
    void throwsExceptionWhenEmailAlreadyExists() {
        String email = "test@example.com";
        when(userRepository.existsByEmailIgnoreCase(email)).thenReturn(true);

        assertThatThrownBy(() -> userService.register(email, "password123", "Name"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void rejectsMalformedEmailWithoutSubstringFailure() {
        assertThatThrownBy(() -> userService.register("not-an-email", "password123", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email address");
    }

    @Test
    void rejectsShortPasswords() {
        assertThatThrownBy(() -> userService.register("test@example.com", "short", "Name"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Password must be at least 8 characters");
    }

    @Test
    void rejectsOverlongDisplayName() {
        assertThatThrownBy(() -> userService.register("test@example.com", "password123", "a".repeat(121)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Display name must be 120 characters or fewer");
    }

    @Test
    void findByEmailReturnsUserWhenExists() {
        String email = "test@example.com";
        AppUser user = new AppUser(email, "pass", "Name");
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));

        AppUser found = userService.findByEmail(email);

        assertThat(found).isEqualTo(user);
    }

    @Test
    void findByEmailThrowsWhenNotFound() {
        String email = "test@example.com";
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findByEmail(email))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User not found");
    }
}
