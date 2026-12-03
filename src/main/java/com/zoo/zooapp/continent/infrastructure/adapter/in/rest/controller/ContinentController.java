package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zoo.zooapp.continent.application.port.in.*;
import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.*;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ContinentController.CONTINENTS_BASE_PATH)
@RequiredArgsConstructor
public class ContinentController {

    static final String CONTINENTS_BASE_PATH = "/api/v1/continents";

    private final CreateContinentUseCase createContinentUseCase;
    private final GetContinentByIdUseCase getContinentByIdUseCase;
    private final ListContinentsUseCase listContinentsUseCase;
    private final UpdateContinentUseCase updateContinentUseCase;
    private final DeleteContinentUseCase deleteContinentUseCase;
    private final ContinentRestMapper continentRestMapper;

    @PostMapping
    public ResponseEntity<ContinentResponse> registerContinent(
            @Valid @RequestBody CreateContinentRequest payload) {
        Continent registered = createContinentUseCase.create(
                continentRestMapper.toCreateCommand(payload));
        URI resourceLocation = URI.create(CONTINENTS_BASE_PATH + "/" + registered.getId());
        return ResponseEntity.created(resourceLocation)
                .body(continentRestMapper.toResponse(registered));
    }

    @GetMapping
    public List<ContinentResponse> listAllContinents() {
        return listContinentsUseCase.listAll(continentRestMapper.toListQuery()).stream()
                .map(continentRestMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ContinentResponse fetchContinentById(@PathVariable("id") UUID continentId) {
        Continent found = getContinentByIdUseCase.getById(
                continentRestMapper.toGetByIdQuery(continentId));
        return continentRestMapper.toResponse(found);
    }

    @PutMapping("/{id}")
    public ContinentResponse renameContinent(
            @PathVariable("id") UUID continentId,
            @Valid @RequestBody UpdateContinentRequest payload) {
        Continent renamed = updateContinentUseCase.update(
                continentRestMapper.toUpdateCommand(continentId, payload));
        return continentRestMapper.toResponse(renamed);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeContinent(@PathVariable("id") UUID continentId) {
        deleteContinentUseCase.delete(continentId);
        return ResponseEntity.noContent().build();
    }
}
