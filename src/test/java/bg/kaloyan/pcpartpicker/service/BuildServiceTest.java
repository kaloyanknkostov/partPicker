package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.AppUser;
import bg.kaloyan.pcpartpicker.repository.OfferRepository;
import bg.kaloyan.pcpartpicker.repository.PcBuildRepository;
import bg.kaloyan.pcpartpicker.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class BuildServiceTest {

    private final PcBuildRepository buildRepository = Mockito.mock(PcBuildRepository.class);
    private final ProductRepository productRepository = Mockito.mock(ProductRepository.class);
    private final OfferRepository offerRepository = Mockito.mock(OfferRepository.class);
    private final BuildService buildService = new BuildService(buildRepository, productRepository, offerRepository, new CompatibilityService());

    @Test
    void rejectsOverlongBuildNamesBeforeLoadingSessionBuild() {
        AppUser user = new AppUser("test@example.com", "encoded", "Test");

        assertThatThrownBy(() -> buildService.saveCurrentBuildForUser("session", user, "a".repeat(161)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Build name must be 160 characters or fewer");

        verify(buildRepository, never()).findFirstBySessionIdOrderByUpdatedAtDesc("session");
    }
}
