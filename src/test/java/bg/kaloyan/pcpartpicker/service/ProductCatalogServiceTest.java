package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import bg.kaloyan.pcpartpicker.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ProductCatalogServiceTest {

    private final ProductRepository productRepository = Mockito.mock(ProductRepository.class);
    private final ProductCatalogService catalogService = new ProductCatalogService(productRepository, new CompatibilityService());

    @Test
    @SuppressWarnings("unchecked")
    void returnsEmptyPageWhenRequestedOffsetIsBeyondFilteredResults() {
        Product cpu = new Product(PartCategory.CPU, "AMD Ryzen 5 7600", SourceType.SEED, "cpu-1");
        cpu.updateCatalogData("AMD Ryzen 5 7600", "AMD", "Ryzen 5 7600", null, null, null, null, java.time.OffsetDateTime.now());

        when(productRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(cpu));

        var page = catalogService.search(
                PartCategory.CPU,
                "",
                PageRequest.of(500, 12, Sort.by("name")),
                false,
                null,
                null,
                null,
                null,
                "name"
        );

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isEqualTo(1);
    }
}
