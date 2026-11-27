package com.atividade.livros.repository;

import com.atividade.livros.model.Livro;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class LivroRepositoryTest {

    @Autowired
    private LivroRepository livroRepository;

    @Test
    void salvarDevePersistirLivro() {
        Livro livro = livro("Dom Casmurro");

        Livro salvo = livroRepository.save(livro);

        assertNotNull(salvo.getId());
        assertEquals("Dom Casmurro", salvo.getTitulo());
        assertEquals("Machado de Assis", salvo.getAutor());
        assertEquals("9788535902778", salvo.getCodigoIsbn());
        assertEquals(59.9, salvo.getPreco());
        assertEquals(LocalDate.of(1899, 1, 1), salvo.getAnoPublicacao());
    }

    @Test
    void buscarPorIdDeveRetornarLivroSalvo() {
        Livro salvo = livroRepository.save(livro("Dom Casmurro"));

        var resultado = livroRepository.findById(salvo.getId());

        assertTrue(resultado.isPresent());
        assertEquals(salvo.getId(), resultado.get().getId());
        assertEquals("Dom Casmurro", resultado.get().getTitulo());
    }

    @Test
    void listarDeveRetornarTodosOsLivrosSalvos() {
        livroRepository.save(livro("Dom Casmurro"));
        livroRepository.save(livro("Memorial do Convento"));

        List<Livro> resultado = livroRepository.findAll();

        assertEquals(2, resultado.size());
    }

    @Test
    void excluirDeveRemoverLivro() {
        Livro salvo = livroRepository.save(livro("Dom Casmurro"));

        livroRepository.deleteById(salvo.getId());

        assertFalse(livroRepository.findById(salvo.getId()).isPresent());
    }

    private Livro livro(String titulo) {
        Livro livro = new Livro();
        livro.setTitulo(titulo);
        livro.setAutor("Machado de Assis");
        livro.setCodigoIsbn("9788535902778");
        livro.setPreco(59.9);
        livro.setAnoPublicacao(LocalDate.of(1899, 1, 1));
        return livro;
    }

}
