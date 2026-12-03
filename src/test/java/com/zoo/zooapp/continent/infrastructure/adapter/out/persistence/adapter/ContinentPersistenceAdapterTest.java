package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({ContinentPersistenceAdapter.class, ContinentPersistenceMapper.class})
class ContinentPersistenceAdapterTest {

    @Autowired
    private ContinentPersistenceAdapter adapter;

    @Test
    void saveAndFindByIdRoundTrip() {
        Continent continent = Continent.create("South America");

        Continent saved = adapter.save(continent);
        Optional<Continent> found = adapter.findById(saved.getId());

        assertThat(found).contains(continent);
    }

    @Test
    void findAllReturnsAllSavedContinents() {
        Continent africa = adapter.save(Continent.create("Africa"));
        Continent europe = adapter.save(Continent.create("Europe"));

        List<Continent> all = adapter.findAll();

        assertThat(all).containsExactlyInAnyOrder(africa, europe);
    }

    @Test
    void existsAndFindByNameIgnoreCaseMatchDifferentCasing() {
        Continent europe = adapter.save(Continent.create("Europe"));

        assertThat(adapter.existsByNameIgnoreCase("europe")).isTrue();
        assertThat(adapter.existsByNameIgnoreCase("EUROPE")).isTrue();
        assertThat(adapter.existsByNameIgnoreCase("Asia")).isFalse();
        assertThat(adapter.findByNameIgnoreCase("eUrOpE")).contains(europe);
    }

    @Test
    void updatePersistsRenamedContinent() {
        Continent original = adapter.save(Continent.create("Europe"));
        Continent renamed = original.rename("Oceania");

        adapter.save(renamed);

        assertThat(adapter.findById(original.getId())).contains(renamed);
    }

    @Test
    void existsByIdAndDeleteByIdRemoveContinent() {
        Continent asia = adapter.save(Continent.create("Asia"));
        UUID id = asia.getId();

        assertThat(adapter.existsById(id)).isTrue();

        adapter.deleteById(id);

        assertThat(adapter.existsById(id)).isFalse();
        assertThat(adapter.findById(id)).isEmpty();
    }
}
