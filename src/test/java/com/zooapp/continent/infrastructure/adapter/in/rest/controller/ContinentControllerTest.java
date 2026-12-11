package com.zooapp.continent.infrastructure.adapter.in.rest.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.zooapp.continent.application.port.in.*;
import com.zooapp.continent.domain.exception.*;
import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.domain.valueobject.ContinentName;
import com.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import com.zooapp.shared.infrastructure.adapter.in.rest.GlobalExceptionHandler;
import com.zooapp.shared.infrastructure.security.SecurityConfig;
import com.zooapp.shared.infrastructure.web.CorrelationIdFilter;
import com.zooapp.shared.infrastructure.web.CorrelationIdProblemAdvice;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContinentController.class)
@EnableWebSecurity
@Import({ContinentRestMapper.class, ContinentExceptionHandler.class, GlobalExceptionHandler.class, SecurityConfig.class,
        CorrelationIdFilter.class, CorrelationIdProblemAdvice.class})
class ContinentControllerTest {

    static final String KEY = "X-API-KEY";
    static final String KEY_VALUE = "change-me";
    static final String URL = "/api/v1/continents";

    @Autowired MockMvc mvc;
    @MockitoBean CreateContinentUseCase create;
    @MockitoBean GetContinentUseCase get;
    @MockitoBean ListContinentsUseCase list;
    @MockitoBean UpdateContinentUseCase update;
    @MockitoBean DeleteContinentUseCase delete;

    Continent sample(UUID id, String name) {
        return Continent.restore(id, ContinentName.of(name), Instant.now(), Instant.now(), null);
    }

    @Test
    void createReturns201() throws Exception {
        UUID id = UUID.randomUUID();
        when(create.execute(any())).thenReturn(sample(id, "Africa"));
        mvc.perform(post(URL).header(KEY, KEY_VALUE).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Africa\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/" + id))
                .andExpect(jsonPath("$.name").value("Africa"));
    }

    @Test
    void createInvalidReturns400WithFieldErrors() throws Exception {
        mvc.perform(post(URL).header(KEY, KEY_VALUE).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"));
        mvc.perform(post(URL).header(KEY, KEY_VALUE).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + "x".repeat(21) + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createDuplicateReturns409() throws Exception {
        when(create.execute(any())).thenThrow(new DuplicateContinentNameException("dup"));
        mvc.perform(post(URL).header(KEY, KEY_VALUE).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Africa\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void listReturnsArrayIncludingEmpty() throws Exception {
        when(list.execute(any())).thenReturn(List.of());
        mvc.perform(get(URL).header(KEY, KEY_VALUE)).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        when(list.execute(any())).thenReturn(List.of(sample(UUID.randomUUID(), "Asia")));
        mvc.perform(get(URL).header(KEY, KEY_VALUE)).andExpect(jsonPath("$[0].name").value("Asia"));
    }

    @Test
    void getFoundAndNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(get.execute(any())).thenReturn(sample(id, "Asia"));
        mvc.perform(get(URL + "/" + id).header(KEY, KEY_VALUE)).andExpect(status().isOk());
        doThrow(new ContinentNotFoundException("nf")).when(get).execute(any());
        mvc.perform(get(URL + "/" + id).header(KEY, KEY_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    void updateStatuses() throws Exception {
        UUID id = UUID.randomUUID();
        when(update.execute(any())).thenReturn(sample(id, "Africa"));
        mvc.perform(put(URL + "/" + id).header(KEY, KEY_VALUE).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Africa\"}")).andExpect(status().isOk());
        mvc.perform(put(URL + "/" + id).header(KEY, KEY_VALUE).contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andExpect(status().isBadRequest());
        doThrow(new ContinentNotFoundException("nf")).when(update).execute(any());
        mvc.perform(put(URL + "/" + id).header(KEY, KEY_VALUE).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"A\"}")).andExpect(status().isNotFound());
        doThrow(new DuplicateContinentNameException("dup")).when(update).execute(any());
        mvc.perform(put(URL + "/" + id).header(KEY, KEY_VALUE).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"A\"}")).andExpect(status().isConflict());
    }

    @Test
    void deleteStatuses() throws Exception {
        UUID id = UUID.randomUUID();
        mvc.perform(delete(URL + "/" + id).header(KEY, KEY_VALUE)).andExpect(status().isNoContent());
        doThrow(new ContinentNotFoundException("nf")).when(delete).execute(any());
        mvc.perform(delete(URL + "/" + id).header(KEY, KEY_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    void missingApiKeyIsUnauthorized() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void errorBodiesCarryCorrelationId() throws Exception {
        doThrow(new ContinentNotFoundException("nf")).when(get).execute(any());
        mvc.perform(get(URL + "/" + UUID.randomUUID()).header(KEY, KEY_VALUE).header("X-Correlation-ID", "req-7"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("X-Correlation-ID", "req-7"))
                .andExpect(jsonPath("$.correlationId").value("req-7"));

        when(create.execute(any())).thenThrow(new DuplicateContinentNameException("dup"));
        mvc.perform(post(URL).header(KEY, KEY_VALUE).header("X-Correlation-ID", "req-8")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Africa\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.correlationId").value("req-8"));
    }
}
