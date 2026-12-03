package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zoo.zooapp.continent.application.port.in.*;
import com.zoo.zooapp.continent.application.port.in.commands.CreateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.commands.UpdateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.queries.GetContinentByIdQuery;
import com.zoo.zooapp.continent.application.port.in.queries.ListContinentsQuery;
import com.zoo.zooapp.continent.domain.exception.ContinentAlreadyExistsException;
import com.zoo.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ContinentController.class)
@Import({ContinentRestMapper.class, ContinentExceptionHandler.class})
class ContinentControllerTest {

    private static final String BASE_URI = "/api/v1/continents";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateContinentUseCase createContinentUseCase;

    @MockitoBean
    private GetContinentByIdUseCase getContinentByIdUseCase;

    @MockitoBean
    private ListContinentsUseCase listContinentsUseCase;

    @MockitoBean
    private UpdateContinentUseCase updateContinentUseCase;

    @MockitoBean
    private DeleteContinentUseCase deleteContinentUseCase;

    @Test
    void postCreatesSouthAmericaWithLocationAndBody() throws Exception {
        UUID generatedId = UUID.fromString("11111111-2222-3333-4444-555555555555");
        Continent saved = Continent.reconstitute(generatedId, "South America");
        when(createContinentUseCase.create(new CreateContinentCommand("South America")))
                .thenReturn(saved);

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"South America\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", BASE_URI + "/" + generatedId))
                .andExpect(jsonPath("$.id").value(generatedId.toString()))
                .andExpect(jsonPath("$.name").value("South America"));
    }

    @Test
    void postTrimsSurroundingWhitespaceBeforeValidationAndUseCase() throws Exception {
        UUID generatedId = UUID.randomUUID();
        Continent saved = Continent.reconstitute(generatedId, "Europe");
        when(createContinentUseCase.create(new CreateContinentCommand("Europe")))
                .thenReturn(saved);

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"  Europe  \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Europe"));

        verify(createContinentUseCase).create(new CreateContinentCommand("Europe"));
    }

    @Test
    void postReturnsProblemDetail400OnBlankMissingOrOversizedName() throws Exception {
        for (String invalidBody : List.of(
                "{\"name\": \"   \"}",
                "{}",
                "{\"name\": \"123456789012345678901\"}")) {
            mockMvc.perform(post(BASE_URI)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").isNotEmpty())
                    .andExpect(jsonPath("$.detail").isNotEmpty());
        }

        verifyNoInteractions(createContinentUseCase);
    }

    @Test
    void postReturnsProblemDetail409OnDuplicateContinent() throws Exception {
        when(createContinentUseCase.create(new CreateContinentCommand("europe")))
                .thenThrow(new ContinentAlreadyExistsException("europe"));

        mockMvc.perform(post(BASE_URI)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"europe\"}"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Continent Already Exists"));
    }

    @Test
    void getAllReturnsJsonArrayOfContinentsOrEmptyArray() throws Exception {
        UUID africaId = UUID.randomUUID();
        UUID asiaId = UUID.randomUUID();
        when(listContinentsUseCase.listAll(new ListContinentsQuery())).thenReturn(List.of(
                Continent.reconstitute(africaId, "Africa"),
                Continent.reconstitute(asiaId, "Asia")));

        mockMvc.perform(get(BASE_URI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(africaId.toString()))
                .andExpect(jsonPath("$[0].name").value("Africa"))
                .andExpect(jsonPath("$[1].name").value("Asia"));

        when(listContinentsUseCase.listAll(new ListContinentsQuery())).thenReturn(List.of());
        mockMvc.perform(get(BASE_URI))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(listContinentsUseCase, times(2)).listAll(new ListContinentsQuery());
    }

    @Test
    void getByIdReturns200WhenFoundAndProblemDetail404WhenMissing() throws Exception {
        UUID existingId = UUID.randomUUID();
        when(getContinentByIdUseCase.getById(new GetContinentByIdQuery(existingId)))
                .thenReturn(Continent.reconstitute(existingId, "Oceania"));

        mockMvc.perform(get(BASE_URI + "/" + existingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(existingId.toString()))
                .andExpect(jsonPath("$.name").value("Oceania"));

        UUID missingId = UUID.randomUUID();
        when(getContinentByIdUseCase.getById(new GetContinentByIdQuery(missingId)))
                .thenThrow(new ContinentNotFoundException(missingId));

        mockMvc.perform(get(BASE_URI + "/" + missingId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void putUpdatesContinentAndMaps400And404And409() throws Exception {
        UUID targetId = UUID.randomUUID();
        when(updateContinentUseCase.update(new UpdateContinentCommand(targetId, "Antarctica")))
                .thenReturn(Continent.reconstitute(targetId, "Antarctica"));

        mockMvc.perform(put(BASE_URI + "/" + targetId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"  Antarctica  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(targetId.toString()))
                .andExpect(jsonPath("$.name").value("Antarctica"));

        mockMvc.perform(put(BASE_URI + "/" + targetId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        UUID missingId = UUID.randomUUID();
        when(updateContinentUseCase.update(new UpdateContinentCommand(missingId, "Asia")))
                .thenThrow(new ContinentNotFoundException(missingId));

        mockMvc.perform(put(BASE_URI + "/" + missingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Asia\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        when(updateContinentUseCase.update(new UpdateContinentCommand(targetId, "Europe")))
                .thenThrow(new ContinentAlreadyExistsException("Europe"));

        mockMvc.perform(put(BASE_URI + "/" + targetId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Europe\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deleteReturns204WhenRemovedAndProblemDetail404WhenMissing() throws Exception {
        UUID existingId = UUID.randomUUID();
        mockMvc.perform(delete(BASE_URI + "/" + existingId))
                .andExpect(status().isNoContent());
        verify(deleteContinentUseCase).delete(existingId);

        UUID missingId = UUID.randomUUID();
        doThrow(new ContinentNotFoundException(missingId))
                .when(deleteContinentUseCase).delete(missingId);

        mockMvc.perform(delete(BASE_URI + "/" + missingId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }
}
