package dev.sdras.caixasugestoes.services;

import dev.sdras.caixasugestoes.config.exception.RecursoNaoLocalizadoException;
import dev.sdras.caixasugestoes.domain.CategoriaEntity;
import dev.sdras.caixasugestoes.domain.dtos.CategoriaDTO;
import dev.sdras.caixasugestoes.respositories.CategoriaRepository;
import dev.sdras.caixasugestoes.respositories.SugestaoRepository;
import dev.sdras.caixasugestoes.config.exception.RegraDeNegocioException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
public class CategoriaService {
    private final CategoriaRepository repository;
    private final SugestaoRepository sugestaoRepository;
    private final ModelMapper modelMapper;

    public CategoriaService(CategoriaRepository repository, SugestaoRepository sugestaoRepository, ModelMapper modelMapper) {
        this.repository = repository;
        this.sugestaoRepository = sugestaoRepository;
        this.modelMapper = modelMapper;
    }

    public CategoriaDTO salvar(CategoriaDTO dto) {
        CategoriaEntity entity = modelMapper.map(dto, CategoriaEntity.class);
        var entitySaved = repository.save(entity);
        return modelMapper.map(entitySaved, CategoriaDTO.class);
    }

    public void excluir(Long id) throws RecursoNaoLocalizadoException, RegraDeNegocioException {
        if (!repository.existsById(id)) {
            throw new RecursoNaoLocalizadoException("Categoria nao encontrada");
        }
        if (sugestaoRepository.existsByCategoriaId(id)) {
            throw new RegraDeNegocioException("Não é possível deletar a categoria, pois existem sugestões associadas a ela.");
        }
        repository.deleteById(id);
    }

    public List<CategoriaDTO> listar() throws RecursoNaoLocalizadoException {
        List<CategoriaDTO> categorias = repository.findAll().stream()
                .map(entity -> modelMapper.map(entity, CategoriaDTO.class))
                .collect(Collectors.toList());

        if (categorias.isEmpty()) {
            throw new RecursoNaoLocalizadoException("Categorias nao encontradas");
        }
        return categorias;
    }

    public CategoriaDTO buscarPorId(Long id) throws RecursoNaoLocalizadoException {
        Optional<CategoriaEntity> entity = repository.findById(id);
        if (entity.isEmpty()) {
            throw new RecursoNaoLocalizadoException("Categoria nao encontrada");
        }
        return modelMapper.map(entity.get(), CategoriaDTO.class);
    }
}
