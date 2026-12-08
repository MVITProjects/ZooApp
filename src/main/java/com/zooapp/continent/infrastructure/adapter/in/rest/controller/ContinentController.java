package com.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zooapp.continent.application.port.in.*;
import com.zooapp.continent.infrastructure.adapter.in.rest.dto.*;
import com.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/continents")
@RequiredArgsConstructor
public class ContinentController {

    private final CreateContinentUseCase createUseCase;
    private final GetContinentUseCase getUseCase;
    private final ListContinentsUseCase listUseCase;
    private final UpdateContinentUseCase updateUseCase;
    private final DeleteContinentUseCase deleteUseCase;
    private final ContinentRestMapper mapper;

    @GetMapping
    public List<ContinentResponse> list() {
        return listUseCase.list(mapper.toListQuery()).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ContinentResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getUseCase.get(mapper.toGetQuery(id)));
    }

    @PostMapping
    public ResponseEntity<ContinentResponse> create(@Valid @RequestBody ContinentRequest request) {
        ContinentResponse body = mapper.toResponse(createUseCase.create(mapper.toCreateCommand(request)));
        return ResponseEntity.created(URI.create("/api/v1/continents/" + body.id())).body(body);
    }

    @PutMapping("/{id}")
    public ContinentResponse update(@PathVariable UUID id, @Valid @RequestBody ContinentRequest request) {
        return mapper.toResponse(updateUseCase.update(mapper.toUpdateCommand(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteUseCase.delete(mapper.toDeleteCommand(id));
        return ResponseEntity.noContent().build();
    }
}
