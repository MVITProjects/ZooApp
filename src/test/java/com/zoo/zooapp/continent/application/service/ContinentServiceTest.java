package com.zoo.zooapp.continent.application.service;

import com.zoo.zooapp.continent.application.port.in.commands.CreateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.commands.UpdateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.queries.GetContinentByIdQuery;
import com.zoo.zooapp.continent.application.port.in.queries.ListContinentsQuery;
import com.zoo.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zoo.zooapp.continent.domain.exception.ContinentAlreadyExistsException;
import com.zoo.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zoo.zooapp.continent.domain.exception.InvalidContinentNameException;
import com.zoo.zooapp.continent.domain.model.Continent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContinentServiceTest {

    @Mock
    private ContinentRepositoryPort repository;

    private ContinentService service;

    @BeforeEach
    void setUp() {
        service = new ContinentService(repository);
    }

    @Test
    void createSavesTrimmedContinentWhenNameIsUnique() {
        when(repository.existsByNameIgnoreCase("Europe")).thenReturn(false);
        when(repository.save(any(Continent.class))).thenAnswer(inv -> inv.getArgument(0));

        Continent created = service.create(new CreateContinentCommand("  Europe  "));

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Europe");
        verify(repository).existsByNameIgnoreCase("Europe");
        verify(repository).save(created);
    }

    @Test
    void createThrowsWhenNameAlreadyExistsIgnoreCase() {
        when(repository.existsByNameIgnoreCase("europe")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateContinentCommand("  europe  ")))
                .isInstanceOf(ContinentAlreadyExistsException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void createThrowsWhenNameIsInvalidWithoutQueryingRepository() {
        assertThatThrownBy(() -> service.create(new CreateContinentCommand("   ")))
                .isInstanceOf(InvalidContinentNameException.class);

        verify(repository, never()).existsByNameIgnoreCase(any());
        verify(repository, never()).save(any());
    }

    @Test
    void getByIdReturnsContinentWhenFound() {
        UUID id = UUID.randomUUID();
        Continent expected = Continent.reconstitute(id, "Asia");
        when(repository.findById(id)).thenReturn(Optional.of(expected));

        Continent actual = service.getById(new GetContinentByIdQuery(id));

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void getByIdThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(new GetContinentByIdQuery(id)))
                .isInstanceOf(ContinentNotFoundException.class);
    }

    @Test
    void getByIdQueryRejectsNullIdAndServiceRejectsNullQuery() {
        assertThatThrownBy(() -> new GetContinentByIdQuery(null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> service.getById(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void listAllReturnsAllContinents() {
        List<Continent> expected = List.of(
                Continent.create("Africa"),
                Continent.create("Europe")
        );
        when(repository.findAll()).thenReturn(expected);

        assertThat(service.listAll(new ListContinentsQuery())).containsExactlyElementsOf(expected);
    }

    @Test
    void listAllRejectsNullQuery() {
        assertThatThrownBy(() -> service.listAll(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void updateRenamesContinentWhenUnique() {
        UUID id = UUID.randomUUID();
        Continent existing = Continent.reconstitute(id, "Europe");
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.findByNameIgnoreCase("Oceania")).thenReturn(Optional.empty());
        when(repository.save(any(Continent.class))).thenAnswer(inv -> inv.getArgument(0));

        Continent updated = service.update(new UpdateContinentCommand(id, "  Oceania  "));

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getName()).isEqualTo("Oceania");
        verify(repository).save(updated);
    }

    @Test
    void updateAllowsSameContinentOwnNameWithDifferentCasing() {
        UUID id = UUID.randomUUID();
        Continent existing = Continent.reconstitute(id, "Europe");
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.findByNameIgnoreCase("EUROPE")).thenReturn(Optional.of(existing));
        when(repository.save(any(Continent.class))).thenAnswer(inv -> inv.getArgument(0));

        Continent updated = service.update(new UpdateContinentCommand(id, "EUROPE"));

        assertThat(updated.getId()).isEqualTo(id);
        assertThat(updated.getName()).isEqualTo("EUROPE");
        verify(repository).save(updated);
    }

    @Test
    void updateThrowsConflictWhenAnotherContinentHasSameName() {
        UUID id = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();
        Continent existing = Continent.reconstitute(id, "Europe");
        Continent other = Continent.reconstitute(otherId, "Asia");
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.findByNameIgnoreCase("asia")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> service.update(new UpdateContinentCommand(id, "asia")))
                .isInstanceOf(ContinentAlreadyExistsException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void updateThrowsNotFoundWhenIdDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(new UpdateContinentCommand(id, "Asia")))
                .isInstanceOf(ContinentNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void deleteDeletesWhenExists() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);

        service.delete(id);

        verify(repository).deleteById(id);
    }

    @Test
    void deleteThrowsNotFoundWhenIdDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(ContinentNotFoundException.class);

        verify(repository, never()).deleteById(any());
    }
}
