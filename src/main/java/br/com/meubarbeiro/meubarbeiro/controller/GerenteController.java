package br.com.meubarbeiro.meubarbeiro.controller;

import br.com.meubarbeiro.meubarbeiro.dto.request.GerenteRequest;
import br.com.meubarbeiro.meubarbeiro.dto.response.GerenteResponse;
import br.com.meubarbeiro.meubarbeiro.service.GerenteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/unidades/{unidadeId}/gerentes")
public class GerenteController {

    private final GerenteService gerenteService;

    public GerenteController(GerenteService gerenteService) {
        this.gerenteService = gerenteService;
    }

    @PostMapping()
    public ResponseEntity<GerenteResponse> criar(@PathVariable Long unidadeId, @Valid @RequestBody GerenteRequest request){
        GerenteResponse response = gerenteService.criar(unidadeId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public GerenteResponse buscar(@PathVariable Long unidadeId, @PathVariable Long id) {
        return gerenteService.buscar(unidadeId, id);
    }
}
