package com.atividade.livros.service;

import com.atividade.livros.model.Livro;
import com.atividade.livros.repository.LivroRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class LivroService {

    private final LivroRepository livroRepository;

    public LivroService(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public Livro cadastrar(Livro livro) {
        return livroRepository.save(livro);
    }

    public List<Livro> listar() {
        return livroRepository.findAll();
    }

    public Optional<Livro> buscarPorId(Long id) {
        return livroRepository.findById(id);
    }

    public Optional<Livro> atualizar(Long id, Livro livroAtualizado) {
        return livroRepository.findById(id)
                .map(livro -> {
                    livro.setAutor(livroAtualizado.getAutor());
                    livro.setTitulo(livroAtualizado.getTitulo());
                    livro.setAnoPublicacao(livroAtualizado.getAnoPublicacao());
                    livro.setCodigoIsbn(livroAtualizado.getCodigoIsbn());
                    livro.setPreco(livroAtualizado.getPreco());
                    return livroRepository.save(livro);
                });
    }

    public boolean excluir(Long id) {
        if (!livroRepository.existsById(id)) {
            return false;
        }
        livroRepository.deleteById(id);
        return true;
    }

}
