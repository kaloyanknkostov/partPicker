package bg.kaloyan.pcpartpicker.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyParserTest {

    private final MoneyParser parser = new MoneyParser();

    @Test
    void parsesBulgarianLevAmounts() {
        assertThat(parser.parseMinor("1 234,56 лв.")).contains(123456L);
        assertThat(parser.parseMinor("899 лв")).contains(89900L);
        assertThat(parser.parseMinor("2.499 BGN")).contains(249900L);
    }

    @Test
    void ignoresMissingPrice() {
        assertThat(parser.parseMinor("виж цена")).isEmpty();
        assertThat(parser.parseMinor(null)).isEmpty();
    }

    @Test
    void parsesRangesAndMalformedPrices() {
        assertThat(parser.parseMinor("679,99 лв. - 750,00 лв.")).contains(67999L);
        assertThat(parser.parseMinor("от 12,34 лв. до 56,78 лв.")).contains(1234L);
        assertThat(parser.parseMinor("679.99.234")).contains(6799923400L);
    }
}
