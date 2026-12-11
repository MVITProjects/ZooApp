package com.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zooapp.continent.application.port.in.CreateContinentUseCase;
import com.zooapp.continent.application.port.in.DeleteContinentUseCase;
import com.zooapp.continent.application.port.in.GetContinentUseCase;
import com.zooapp.continent.application.port.in.ListContinentsUseCase;
import com.zooapp.continent.application.port.in.UpdateContinentUseCase;
import com.zooapp.continent.infrastructure.adapter.in.rest.dto.ContinentRequest;
import com.zooapp.continent.infrastructure.adapter.in.rest.dto.ContinentResponse;
import com.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/continents")
@RequiredArgsConstructor
@Slf4j
public class ContinentController {

    private final CreateContinentUseCase createUseCase;
    private final GetContinentUseCase getUseCase;
    private final ListContinentsUseCase listUseCase;
    private final UpdateContinentUseCase updateUseCase;
    private final DeleteContinentUseCase deleteUseCase;
    private final ContinentRestMapper mapper;

    @PostMapping
    public ResponseEntity<ContinentResponse> create(@Valid @RequestBody ContinentRequest request) {
        log.info("Calling CreateContinentUseCase: name={}", request.name());
        ContinentResponse body = mapper.toResponse(createUseCase.execute(mapper.toCreateCommand(request)));
        log.info("CreateContinentUseCase completed: id={}", body.id());
        return ResponseEntity.created(URI.create("/api/v1/continents/" + body.id())).body(body);
    }

    @GetMapping
    public List<ContinentResponse> list() {
        log.info("Calling ListContinentsUseCase");
        List<ContinentResponse> body = listUseCase.execute(mapper.toListQuery()).stream().map(mapper::toResponse).toList();
        log.info("ListContinentsUseCase completed: count={}", body.size());
        return body;
    }

    @GetMapping("/{id}")
    public ContinentResponse get(@PathVariable UUID id) {
        log.info("Calling GetContinentUseCase: id={}", id);
        ContinentResponse body = mapper.toResponse(getUseCase.execute(mapper.toGetQuery(id)));
        log.info("GetContinentUseCase completed: id={}", body.id());
        return body;
    }

    @PutMapping("/{id}")
    public ContinentResponse update(@PathVariable UUID id, @Valid @RequestBody ContinentRequest request) {
        log.info("Calling UpdateContinentUseCase: id={}, name={}", id, request.name());
        ContinentResponse body = mapper.toResponse(updateUseCase.execute(mapper.toUpdateCommand(id, request)));
        log.info("UpdateContinentUseCase completed: id={}", body.id());
        return body;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Calling DeleteContinentUseCase: id={}", id);
        deleteUseCase.execute(mapper.toDeleteCommand(id));
        log.info("DeleteContinentUseCase completed: id={}", id);
        return ResponseEntity.noContent().build();
    }
}
