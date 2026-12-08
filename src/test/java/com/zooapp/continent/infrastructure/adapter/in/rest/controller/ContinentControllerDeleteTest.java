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
class ContinentControllerDeleteTest {

    private static final String URL = "/api/v1/continents";

    @Autowired MockMvc mvc;
    @MockitoBean CreateContinentUseCase create;
    @MockitoBean GetContinentUseCase get;
    @MockitoBean ListContinentsUseCase list;
    @MockitoBean UpdateContinentUseCase update;
    @MockitoBean DeleteContinentUseCase delete;

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete(URL + "/" + UUID.randomUUID()).header("X-API-KEY", "test-key"))
                .andExpect(status().isNoContent());
    }

    @Test
    void missingIs404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ContinentNotFoundException(id)).when(delete).delete(any());
        mvc.perform(delete(URL + "/" + id).header("X-API-KEY", "test-key"))
                .andExpect(status().isNotFound());
    }

    @Test
    void inUseIs409() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ContinentInUseException(id)).when(delete).delete(any());
        mvc.perform(delete(URL + "/" + id).header("X-API-KEY", "test-key"))
                .andExpect(status().isConflict());
    }
}
