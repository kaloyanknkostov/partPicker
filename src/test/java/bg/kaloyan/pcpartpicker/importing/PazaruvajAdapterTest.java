package bg.kaloyan.pcpartpicker.importing;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.service.ManufacturerNormalizer;
import bg.kaloyan.pcpartpicker.service.MoneyParser;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class PazaruvajAdapterTest {

    @Test
    void parsesProductCardsFromFixture() throws Exception {
        PazaruvajAdapter adapter = new PazaruvajAdapter(
                new PazaruvajSourceProperties(),
                new MoneyParser(),
                new ManufacturerNormalizer(),
                new SpecKeyNormalizer()
        );
        String html = new String(getClass().getResourceAsStream("/fixtures/pazaruvaj-cpu.html").readAllBytes(), StandardCharsets.UTF_8);
        Document document = Jsoup.parse(html, "https://www.pazaruvaj.com/c/procesori-c3139/");

        var products = adapter.parseCategory(document, PartCategory.CPU, 10);

        assertThat(products).hasSize(2);
        assertThat(products.getFirst().name()).isEqualTo("AMD Ryzen 7 7800X3D");
        assertThat(products.getFirst().sourceProductId()).isEqualTo("954096393");
        assertThat(products.getFirst().priceBgnMinor()).isEqualTo(67999L);
        assertThat(products.getFirst().specs()).containsEntry("socket", "AM5");
    }
}
