package dev.sdras.caixasugestoes.resources;

import dev.sdras.caixasugestoes.config.exception.RecursoNaoLocalizadoException;
import dev.sdras.caixasugestoes.domain.dtos.CategoriaDTO;
import dev.sdras.caixasugestoes.services.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Tag(name = "Categorias", description = "Categorias das sugestões")
@RequiredArgsConstructor
@RestController
@RequestMapping("/categorias")
public class CategoriasResource {

    private final CategoriaService categoriaService;

    @PostMapping
    public ResponseEntity<?> criar(@Valid @RequestBody CategoriaDTO dto) {
        try {
            CategoriaDTO categoria = categoriaService.salvar(dto);
            URI uri = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(categoria.getId())
                    .toUri();
            return ResponseEntity.created(uri).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Excluir endpoint removed in favor of consolidated deletion below

    @Operation(summary = "Listar todas as categorias")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categorias listadas com sucesso"),
            @ApiResponse(responseCode = "404", description = "Categorias não localizadas") })
    @GetMapping
    public List<CategoriaDTO> getCategorias() throws RecursoNaoLocalizadoException {
        return categoriaService.listar();
    }

    @Operation(summary = "Buscar categoria por id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoria encontrada"),
            @ApiResponse(responseCode = "404", description = "Categoria não localizada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaDTO> getCategoriaPorId(@PathVariable Long id) throws RecursoNaoLocalizadoException {
        CategoriaDTO categoriaDTO = categoriaService.buscarPorId(id);
        return ResponseEntity.ok(categoriaDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaDTO> atualizarCategoria(@PathVariable Long id,
            @Valid @RequestBody CategoriaDTO categoriaDTO) throws RecursoNaoLocalizadoException {
        // Simple update: ensure exists then save incoming DTO with id
        categoriaService.buscarPorId(id);
        categoriaDTO.setId(id);
        CategoriaDTO categoriaAtualizada = categoriaService.salvar(categoriaDTO);
        return ResponseEntity.ok(categoriaAtualizada);
    }

    @Operation(summary = "Exclui categoria existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoria excluída com sucesso"),
            @ApiResponse(responseCode = "400", description = "Não é possível deletar a categoria, pois existem sugestões associadas a ela"),
            @ApiResponse(responseCode = "404", description = "Categoria não localizada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarCategoria(@PathVariable Long id) throws RecursoNaoLocalizadoException, dev.sdras.caixasugestoes.config.exception.RegraDeNegocioException {
        categoriaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // TODO: Criar end-point para atualização de categórias

    // TODO: Criar end-point para busca de categorias por id

    // TODO: Criar end-point excluir categoria validando se a categoria está
    // associada a alguma sugestão, caso esteja, não permitir a exclusão lançando
    // uma RegraDeNegocioException, inclua também a documentação em Swagger
}
