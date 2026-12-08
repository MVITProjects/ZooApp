package com.zooapp.continent.infrastructure.adapter.in.rest.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.zooapp.shared.infrastructure.security.SecurityConfig;
import com.zooapp.continent.application.port.in.*;
import com.zooapp.continent.domain.exception.*;
import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContinentController.class)
@EnableWebSecurity
@Import({SecurityConfig.class, ContinentRestMapper.class})
@TestPropertySource(properties = {"app.security.api-key=test-key", "app.security.api-key-header=X-API-KEY"})
class ContinentControllerCreateTest {

    private static final String URL = "/api/v1/continents";

    @Autowired MockMvc mvc;
    @MockitoBean CreateContinentUseCase create;
    @MockitoBean GetContinentUseCase get;
    @MockitoBean ListContinentsUseCase list;
    @MockitoBean UpdateContinentUseCase update;
    @MockitoBean DeleteContinentUseCase delete;

    private String body(String name) { return "{\"name\":\"" + name + "\"}"; }

    @Test
    void createReturns201WithLocation() throws Exception {
        Continent c = Continent.create("Africa");
        when(create.create(any())).thenReturn(c);
        mvc.perform(post(URL).header("X-API-KEY", "test-key")
                        .contentType(MediaType.APPLICATION_JSON).content(body("Africa")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/" + c.id()))
                .andExpect(jsonPath("$.name").value("Africa"));
    }

    @Test
    void blankNameIs400WithFieldError() throws Exception {
        mvc.perform(post(URL).header("X-API-KEY", "test-key")
                        .contentType(MediaType.APPLICATION_JSON).content(body(" ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"));
        verifyNoInteractions(create);
    }

    @Test
    void tooLongNameIs400() throws Exception {
        mvc.perform(post(URL).header("X-API-KEY", "test-key")
                        .contentType(MediaType.APPLICATION_JSON).content(body("x".repeat(21))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    @Test
    void duplicateIs409() throws Exception {
        when(create.create(any())).thenThrow(new DuplicateContinentNameException("Africa"));
        mvc.perform(post(URL).header("X-API-KEY", "test-key")
                        .contentType(MediaType.APPLICATION_JSON).content(body("Africa")))
                .andExpect(status().isConflict());
    }
}
