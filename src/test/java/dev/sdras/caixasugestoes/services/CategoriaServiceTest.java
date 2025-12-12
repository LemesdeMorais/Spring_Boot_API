package dev.sdras.caixasugestoes.services;

import dev.sdras.caixasugestoes.config.exception.RecursoNaoLocalizadoException;
import dev.sdras.caixasugestoes.config.exception.RegraDeNegocioException;
import dev.sdras.caixasugestoes.domain.dtos.CategoriaDTO;
import dev.sdras.caixasugestoes.respositories.CategoriaRepository;
import dev.sdras.caixasugestoes.respositories.SugestaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private SugestaoRepository sugestaoRepository;

    @Mock
    private org.modelmapper.ModelMapper modelMapper;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void deveSalvarCategoriaComSucesso() {
        CategoriaDTO categoria = new CategoriaDTO();
        categoria.setDescricao("Elogios");

        // Mock conversão DTO -> Entity e Entity -> DTO
        dev.sdras.caixasugestoes.domain.CategoriaEntity entity = new dev.sdras.caixasugestoes.domain.CategoriaEntity();
        entity.setDescricao("Elogios");

        when(modelMapper.map(categoria, dev.sdras.caixasugestoes.domain.CategoriaEntity.class)).thenReturn(entity);
        when(categoriaRepository.save(any())).thenReturn(entity);
        when(modelMapper.map(entity, CategoriaDTO.class)).thenReturn(categoria);

        CategoriaDTO resultado = categoriaService.salvar(categoria);

        assertNotNull(resultado);
        assertEquals("Elogios", resultado.getDescricao());
        verify(categoriaRepository).save(any());
    }

    @Test
    void deveExcluirCategoriaQuandoNaoPossuirSugestoes() throws Exception {
        Long id = 1L;
        when(categoriaRepository.existsById(id)).thenReturn(true);
        when(sugestaoRepository.existsByCategoriaId(id)).thenReturn(false);
        categoriaService.excluir(id);
        verify(categoriaRepository).deleteById(id);
    }

    @Test
    void deveLancarExcecaoQuandoCategoriaPossuirSugestoes() throws Exception {
        Long id = 1L;
        when(categoriaRepository.existsById(id)).thenReturn(true);
        when(sugestaoRepository.existsByCategoriaId(id)).thenReturn(true);
        assertThrows(RegraDeNegocioException.class,
                () -> categoriaService.excluir(id));
        verify(categoriaRepository, never()).deleteById(id);
    }

    @Test
    void deveLancarExcecaoQuandoCategoriaNaoExistir() throws Exception {
        Long id = 1L;
        when(categoriaRepository.existsById(id)).thenReturn(false);
        assertThrows(RecursoNaoLocalizadoException.class,
                () -> categoriaService.excluir(id));
    }
}
