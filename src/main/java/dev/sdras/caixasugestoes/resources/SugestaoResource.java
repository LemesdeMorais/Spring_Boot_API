package dev.sdras.caixasugestoes.resources;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import dev.sdras.caixasugestoes.domain.dtos.SugestaoDTO;
import dev.sdras.caixasugestoes.services.SugestaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@Tag(name = "Sugestões", description = "Sugestões citadas pelo Darlan")
@RequiredArgsConstructor
@RestController
@RequestMapping("/sugestoes")
public class SugestaoResource {

    private final SugestaoService sugestaoService;

    @Operation(summary = "Cria uma nova sugestão")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Sugestão criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Erro ao criar a sugestão")
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ResponseEntity<?> criar(@Valid @RequestBody SugestaoDTO dto) {
        SugestaoDTO sugestao = sugestaoService.salvar(dto);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(sugestao.getId()).toUri();
        return ResponseEntity.created(uri).build();
    }

    @Operation(summary = "Listar todas as sugestões")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sugestões listadas com sucesso"),
            @ApiResponse(responseCode = "404", description = "Sugestões não localizadas") })
    @GetMapping
    public List<SugestaoDTO> listar() {
        return sugestaoService.listar();
    }

        @Operation(summary = "Buscar sugestão por id")
        @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sugestão encontrada"),
            @ApiResponse(responseCode = "404", description = "Sugestão não localizada")
        })
        @GetMapping("/{id}")
        public ResponseEntity<SugestaoDTO> obterPorId(@PathVariable Long id) {
        var sugestao = sugestaoService.obterPorId(id);
        return sugestao.map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
        }

    @Operation(summary = "Exclui sugestão existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sugestão excluida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Sugestão não localizada")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!sugestaoService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        sugestaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // TODO: Criar end-point para busca de sugestões por id incluindo a documentação
    // em Swagger

    // TODO: Criar end-point excluir sugestão, inclua também a documentação em
    // Swagger
}
