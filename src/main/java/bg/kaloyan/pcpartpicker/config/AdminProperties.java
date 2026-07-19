package bg.kaloyan.pcpartpicker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(
        String username,
        String password
) {
    public AdminProperties {
        username = username == null ? "" : username.trim();
        password = password == null ? "" : password;
        if (hasText(username) != hasText(password)) {
            throw new IllegalArgumentException("Both app.admin.username and app.admin.password must be set to enable the bootstrap admin user");
        }
    }

    public boolean enabled() {
        return hasText(username) && hasText(password);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
