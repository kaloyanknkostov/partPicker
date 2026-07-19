package bg.kaloyan.pcpartpicker.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AdminPropertiesTest {

    @Test
    void blankCredentialsDisableBootstrapAdmin() {
        AdminProperties properties = new AdminProperties("", "");

        assertThat(properties.enabled()).isFalse();
    }

    @Test
    void bothCredentialsEnableBootstrapAdmin() {
        AdminProperties properties = new AdminProperties(" admin ", "secret");

        assertThat(properties.enabled()).isTrue();
        assertThat(properties.username()).isEqualTo("admin");
        assertThat(properties.password()).isEqualTo("secret");
    }

    @Test
    void partialCredentialsFailFast() {
        assertThatThrownBy(() -> new AdminProperties("admin", ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Both app.admin.username and app.admin.password");

        assertThatThrownBy(() -> new AdminProperties("", "secret"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Both app.admin.username and app.admin.password");
    }
}
