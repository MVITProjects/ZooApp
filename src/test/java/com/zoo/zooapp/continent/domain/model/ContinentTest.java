package com.zoo.zooapp.continent.domain.model;

import com.zoo.zooapp.continent.domain.exception.InvalidContinentNameException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContinentTest {

    @Test
    void createGeneratesUuidAndTrimsName() {
        Continent continent = Continent.create("  South America  ");

        assertThat(continent.getId()).isNotNull();
        assertThat(continent.getName()).isEqualTo("South America");
    }

    @Test
    void createAcceptsNameAtMaxLength() {
        String twentyChars = "12345678901234567890";
        Continent continent = Continent.create("  " + twentyChars + "  ");

        assertThat(continent.getName()).isEqualTo(twentyChars);
    }

    @Test
    void createRejectsNullOrBlankName() {
        assertThatThrownBy(() -> Continent.create(null))
                .isInstanceOf(InvalidContinentNameException.class);
        assertThatThrownBy(() -> Continent.create(""))
                .isInstanceOf(InvalidContinentNameException.class);
        assertThatThrownBy(() -> Continent.create("   "))
                .isInstanceOf(InvalidContinentNameException.class);
    }

    @Test
    void createRejectsNameLongerThanTwentyCharacters() {
        String twentyOneChars = "123456789012345678901";

        assertThatThrownBy(() -> Continent.create(twentyOneChars))
                .isInstanceOf(InvalidContinentNameException.class);
    }

    @Test
    void reconstitutePreservesIdAndTrimsName() {
        UUID id = UUID.randomUUID();
        Continent continent = Continent.reconstitute(id, "  Europe  ");

        assertThat(continent.getId()).isEqualTo(id);
        assertThat(continent.getName()).isEqualTo("Europe");
    }

    @Test
    void reconstituteRejectsNullId() {
        assertThatThrownBy(() -> Continent.reconstitute(null, "Europe"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void renameReturnsNewInstanceWithSameIdAndValidatedTrimmedName() {
        Continent original = Continent.create("Europe");
        Continent renamed = original.rename("  Asia  ");

        assertThat(renamed).isNotSameAs(original);
        assertThat(renamed.getId()).isEqualTo(original.getId());
        assertThat(renamed.getName()).isEqualTo("Asia");
        assertThat(original.getName()).isEqualTo("Europe");
    }

    @Test
    void renameRejectsInvalidName() {
        Continent continent = Continent.create("Africa");

        assertThatThrownBy(() -> continent.rename("   "))
                .isInstanceOf(InvalidContinentNameException.class);
        assertThatThrownBy(() -> continent.rename("A".repeat(21)))
                .isInstanceOf(InvalidContinentNameException.class);
    }
}
