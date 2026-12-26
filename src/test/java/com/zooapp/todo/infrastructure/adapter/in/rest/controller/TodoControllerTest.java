package com.zooapp.todo.infrastructure.adapter.in.rest.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zooapp.shared.infrastructure.security.SecurityConfig;
import com.zooapp.shared.infrastructure.security.SecurityErrorHandler;
import com.zooapp.shared.infrastructure.web.RequestLoggingInterceptor;
import com.zooapp.shared.infrastructure.web.ResponseLoggingInterceptor;
import com.zooapp.todo.application.port.in.CreateTodoUseCase;
import com.zooapp.todo.application.port.in.DeleteTodoUseCase;
import com.zooapp.todo.application.port.in.GetTodoUseCase;
import com.zooapp.todo.application.port.in.ListTodosUseCase;
import com.zooapp.todo.application.port.in.UpdateTodoUseCase;
import com.zooapp.todo.domain.exception.TodoNotFoundException;
import com.zooapp.todo.domain.model.Todo;
import com.zooapp.todo.infrastructure.adapter.in.rest.mapper.TodoRestMapper;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@EnableWebSecurity
@WebMvcTest(TodoController.class)
@Import({
    SecurityConfig.class,
    SecurityErrorHandler.class,
    RequestLoggingInterceptor.class,
    ResponseLoggingInterceptor.class,
    TodoRestMapper.class,
    TodoExceptionHandler.class
})
@TestPropertySource(properties = {"app.security.api-key-header=X-API-KEY", "app.security.api-key=k"})
class TodoControllerTest {

    private static final String KEY = "X-API-KEY";
    private static final String BASE = "/api/v1/todos";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CreateTodoUseCase createTodo;

    @MockitoBean
    private GetTodoUseCase getTodo;

    @MockitoBean
    private ListTodosUseCase listTodos;

    @MockitoBean
    private UpdateTodoUseCase updateTodo;

    @MockitoBean
    private DeleteTodoUseCase deleteTodo;

    private static Todo todo(UUID id, String name, boolean done) {
        return Todo.reconstitute(id, name, done, Instant.now(), Instant.now(), null);
    }

    @Test
    void createReturns201() throws Exception {
        UUID id = UUID.randomUUID();
        given(createTodo.create(any())).willReturn(todo(id, "Buy food", false));
        mvc.perform(post(BASE)
                        .header(KEY, "k")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Buy food\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(id.toString()))
                .andExpect(jsonPath("$.data.done").value(false));
    }

    @Test
    void createBlankNameReturns400WithFieldViolation() throws Exception {
        mvc.perform(post(BASE)
                        .header(KEY, "k")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("name"));
    }

    @Test
    void listReturns200() throws Exception {
        given(listTodos.list(any())).willReturn(List.of(todo(UUID.randomUUID(), "a", false)));
        mvc.perform(get(BASE).header(KEY, "k"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("a"));
    }

    @Test
    void getReturns200And404() throws Exception {
        UUID id = UUID.randomUUID();
        given(getTodo.get(any())).willReturn(todo(id, "a", false));
        mvc.perform(get(BASE + "/" + id).header(KEY, "k")).andExpect(status().isOk());
        UUID missing = UUID.randomUUID();
        given(getTodo.get(any())).willThrow(new TodoNotFoundException(missing));
        mvc.perform(get(BASE + "/" + missing).header(KEY, "k")).andExpect(status().isNotFound());
    }

    @Test
    void putReturns200And400And404() throws Exception {
        UUID id = UUID.randomUUID();
        given(updateTodo.update(any())).willReturn(todo(id, "b", true));
        mvc.perform(put(BASE + "/" + id)
                        .header(KEY, "k")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"b\",\"done\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.done").value(true));
        mvc.perform(put(BASE + "/" + id)
                        .header(KEY, "k")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"done\":true}"))
                .andExpect(status().isBadRequest());
        given(updateTodo.update(any())).willThrow(new TodoNotFoundException(id));
        mvc.perform(put(BASE + "/" + id)
                        .header(KEY, "k")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"b\",\"done\":true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204ThenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        mvc.perform(delete(BASE + "/" + id).header(KEY, "k")).andExpect(status().isNoContent());
        doThrow(new TodoNotFoundException(id)).when(deleteTodo).delete(any());
        mvc.perform(delete(BASE + "/" + id).header(KEY, "k")).andExpect(status().isNotFound());
    }
}
