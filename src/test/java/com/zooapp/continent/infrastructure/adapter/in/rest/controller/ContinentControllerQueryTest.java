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
class ContinentControllerQueryTest {

    private static final String URL = "/api/v1/continents";

    @Autowired MockMvc mvc;
    @MockitoBean CreateContinentUseCase create;
    @MockitoBean GetContinentUseCase get;
    @MockitoBean ListContinentsUseCase list;
    @MockitoBean UpdateContinentUseCase update;
    @MockitoBean DeleteContinentUseCase delete;

    @Test
    void listReturnsContinents() throws Exception {
        when(list.list(any())).thenReturn(List.of(Continent.create("Africa")));
        mvc.perform(get(URL).header("X-API-KEY", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Africa"));
    }

    @Test
    void listEmpty() throws Exception {
        when(list.list(any())).thenReturn(List.of());
        mvc.perform(get(URL).header("X-API-KEY", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getOne() throws Exception {
        Continent c = Continent.create("Asia");
        when(get.get(any())).thenReturn(c);
        mvc.perform(get(URL + "/" + c.id()).header("X-API-KEY", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asia"));
    }

    @Test
    void getMissingIs404() throws Exception {
        UUID id = UUID.randomUUID();
        when(get.get(any())).thenThrow(new ContinentNotFoundException(id));
        mvc.perform(get(URL + "/" + id).header("X-API-KEY", "test-key"))
                .andExpect(status().isNotFound());
    }

    @Test
    void badIdIs400() throws Exception {
        mvc.perform(get(URL + "/not-a-uuid").header("X-API-KEY", "test-key"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingApiKeyIs401() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }
}
