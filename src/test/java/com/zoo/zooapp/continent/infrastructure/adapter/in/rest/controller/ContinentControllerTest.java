package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zoo.zooapp.continent.application.command.DeleteContinentCommand;
import com.zoo.zooapp.continent.application.query.GetContinentQuery;
import com.zoo.zooapp.continent.application.query.ListContinentsQuery;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.zoo.zooapp.continent.application.port.in.*;
import com.zoo.zooapp.continent.domain.exception.*;
import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContinentController.class)
@Import({ContinentRestMapper.class, ContinentExceptionHandler.class})
class ContinentControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean CreateContinentUseCase create;
    @MockitoBean GetContinentUseCase get;
    @MockitoBean ListContinentsUseCase list;
    @MockitoBean UpdateContinentUseCase update;
    @MockitoBean DeleteContinentUseCase delete;

    static final String JSON = "{\"name\":\"Africa\"}";

    @Test
    void createReturns201WithLocation() throws Exception {
        Continent c = Continent.create("Africa");
        when(create.create(any())).thenReturn(c);
        mvc.perform(post("/api/continents").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/continents/" + c.getId()))
                .andExpect(jsonPath("$.name").value("Africa"))
                .andExpect(jsonPath("$.id").value(c.getId().toString()));
    }

    @Test
    void createInvalidIs400() throws Exception {
        when(create.create(any())).thenThrow(new InvalidContinentException("bad"));
        mvc.perform(post("/api/continents").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("bad"));
    }

    @Test
    void createWithoutBodyIs400() throws Exception {
        mvc.perform(post("/api/continents").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDuplicateIs409() throws Exception {
        when(create.create(any())).thenThrow(new DuplicateContinentException("Africa"));
        mvc.perform(post("/api/continents").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void getFoundNotFoundAndMalformed() throws Exception {
        Continent c = Continent.create("Asia");
        when(get.get(new GetContinentQuery(c.getId()))).thenReturn(c);
        UUID missing = UUID.randomUUID();
        when(get.get(new GetContinentQuery(missing))).thenThrow(new ContinentNotFoundException(missing));
        mvc.perform(get("/api/continents/" + c.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asia"));
        mvc.perform(get("/api/continents/" + missing)).andExpect(status().isNotFound());
        mvc.perform(get("/api/continents/not-a-uuid")).andExpect(status().isBadRequest());
    }

    @Test
    void listReturnsArrayOrEmpty() throws Exception {
        when(list.list(new ListContinentsQuery())).thenReturn(List.of());
        mvc.perform(get("/api/continents")).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        when(list.list(new ListContinentsQuery())).thenReturn(List.of(Continent.create("Asia"), Continent.create("Europe")));
        mvc.perform(get("/api/continents")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateStatuses() throws Exception {
        UUID id = UUID.randomUUID();
        when(update.update(any())).thenReturn(Continent.restore(id, "Africa"));
        mvc.perform(put("/api/continents/" + id).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()));

        doThrow(new InvalidContinentException("bad")).when(update).update(any());
        mvc.perform(put("/api/continents/" + id).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isBadRequest());
        doThrow(new ContinentNotFoundException(id)).when(update).update(any());
        mvc.perform(put("/api/continents/" + id).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isNotFound());
        doThrow(new DuplicateContinentException("Africa")).when(update).update(any());
        mvc.perform(put("/api/continents/" + id).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/continents/xyz").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteStatuses() throws Exception {
        UUID id = UUID.randomUUID();
        mvc.perform(delete("/api/continents/" + id)).andExpect(status().isNoContent());
        doThrow(new ContinentNotFoundException(id)).when(delete).delete(new DeleteContinentCommand(id));
        mvc.perform(delete("/api/continents/" + id)).andExpect(status().isNotFound());
        UUID used = UUID.randomUUID();
        doThrow(new ContinentHasCountriesException(used)).when(delete).delete(new DeleteContinentCommand(used));
        mvc.perform(delete("/api/continents/" + used)).andExpect(status().isConflict());
        mvc.perform(delete("/api/continents/xyz")).andExpect(status().isBadRequest());
    }

    @Test
    void uniqueNameViolationIs409WithDuplicateMessage() throws Exception {
        when(create.create(any())).thenThrow(
                new DataIntegrityViolationException("could not execute: constraint UQ_CONTINENT_NAME violated"));
        mvc.perform(post("/api/continents").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate continent"));
    }

    @Test
    void otherIntegrityViolationIs409WithoutDuplicateMessage() throws Exception {
        when(create.create(any())).thenThrow(new DataIntegrityViolationException("FK_COUNTRY_CONTINENT violated"));
        mvc.perform(post("/api/continents").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Data conflict"));
    }

    // --- boundary validation (constitution VIII)

    static final String TOO_LONG = "{\"name\":\"" + "x".repeat(21) + "\"}";

    @Test
    void createRejectsInvalidNameWithFieldErrors() throws Exception {
        for (String body : new String[] {"{\"name\":\" \"}", "{\"name\":\"\"}", "{}", "{\"name\":null}", TOO_LONG}) {
            mvc.perform(post("/api/continents").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("name"))
                    .andExpect(jsonPath("$.errors[0].message").isNotEmpty());
        }
        verifyNoInteractions(create);
    }

    @Test
    void createAcceptsTwentyCharactersPaddedWithSpaces() throws Exception {
        when(create.create(any())).thenReturn(Continent.create("x".repeat(20)));
        mvc.perform(post("/api/continents").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  " + "x".repeat(20) + "  \"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void updateRejectsInvalidNameWithFieldErrors() throws Exception {
        UUID id = UUID.randomUUID();
        for (String body : new String[] {"{\"name\":\" \"}", TOO_LONG}) {
            mvc.perform(put("/api/continents/" + id).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("name"));
        }
        verifyNoInteractions(update);
    }
}
