package dev.sdras.caixasugestoes.resources;
import dev.sdras.caixasugestoes.resources.SugestaoResource;

import dev.sdras.caixasugestoes.services.SugestaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SugestaoResource.class)
class SugestaoResourceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SugestaoService sugestaoService;

    @Test
    void deveExcluirSugestaoComSucesso() throws Exception {
        // O endpoint exige que existsById retorne true para excluir
        org.mockito.Mockito.when(sugestaoService.existsById(1L)).thenReturn(true);
        doNothing().when(sugestaoService).excluir(1L);

        mockMvc.perform(delete("/sugestoes/1"))
                .andExpect(status().isNoContent());
    }
}
