package dev.sdras.caixasugestoes.resources;

import dev.sdras.caixasugestoes.domain.dtos.CategoriaDTO;
import dev.sdras.caixasugestoes.services.CategoriaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.persistence.EntityNotFoundException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoriasResource.class)
class CategoriasResourceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoriaService categoriaService;

    @Test
    void deveBuscarCategoriaPorIdComSucesso() throws Exception {
        CategoriaDTO categoria = new CategoriaDTO();
        categoria.setId(1L);
        categoria.setDescricao("Sugestões");

        when(categoriaService.buscarPorId(1L))
                .thenReturn(categoria);

        mockMvc.perform(get("/categorias/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Sugestões"));
    }

    @Test
    void deveRetornar404QuandoCategoriaNaoExistir() throws Exception {
        when(categoriaService.buscarPorId(1L))
                .thenThrow(EntityNotFoundException.class);

        mockMvc.perform(get("/categorias/1"))
                .andExpect(status().isNotFound());
    }

}
