package com.atividade.livros.service;

import com.atividade.livros.model.Livro;
import com.atividade.livros.repository.LivroRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;

    @InjectMocks
    private LivroService livroService;

    @Test
    void cadastrarDeveSalvarLivro() {
        Livro livro = livro();
        when(livroRepository.save(livro)).thenReturn(livro);

        Livro resultado = livroService.cadastrar(livro);

        assertSame(livro, resultado);
        verify(livroRepository).save(livro);
    }

    @Test
    void listarDeveRetornarTodosOsLivros() {
        Livro livro = livro();
        when(livroRepository.findAll()).thenReturn(List.of(livro));

        List<Livro> resultado = livroService.listar();

        assertEquals(1, resultado.size());
        assertEquals("Dom Casmurro", resultado.get(0).getTitulo());
        verify(livroRepository).findAll();
    }

    @Test
    void buscarPorIdDeveRetornarLivroExistente() {
        Livro livro = livro();
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));

        Optional<Livro> resultado = livroService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getId());
        verify(livroRepository).findById(1L);
    }

    @Test
    void buscarPorIdDeveRetornarVazioParaLivroInexistente() {
        when(livroRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Livro> resultado = livroService.buscarPorId(99L);

        assertTrue(resultado.isEmpty());
        verify(livroRepository).findById(99L);
    }

    @Test
    void atualizarDeveAtualizarLivroExistente() {
        Livro existente = livro();
        Livro atualizado = new Livro();
        atualizado.setTitulo("Memorial do Convento");
        atualizado.setAutor("José Saramago");
        atualizado.setCodigoIsbn("9788535910224");
        atualizado.setPreco(74.5);
        atualizado.setAnoPublicacao(LocalDate.of(1982, 1, 1));
        when(livroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(livroRepository.save(existente)).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Livro> resultado = livroService.atualizar(1L, atualizado);

        assertTrue(resultado.isPresent());
        assertEquals("Memorial do Convento", resultado.get().getTitulo());
        assertEquals("José Saramago", resultado.get().getAutor());
        assertEquals("9788535910224", resultado.get().getCodigoIsbn());
        assertEquals(74.5, resultado.get().getPreco());
        assertEquals(LocalDate.of(1982, 1, 1), resultado.get().getAnoPublicacao());
        verify(livroRepository).save(existente);
    }

    @Test
    void atualizarDeveRetornarVazioParaLivroInexistente() {
        Livro atualizado = livro();
        when(livroRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Livro> resultado = livroService.atualizar(99L, atualizado);

        assertTrue(resultado.isEmpty());
        verify(livroRepository, never()).save(any());
    }

    @Test
    void excluirDeveExcluirLivroExistente() {
        when(livroRepository.existsById(1L)).thenReturn(true);

        boolean resultado = livroService.excluir(1L);

        assertTrue(resultado);
        verify(livroRepository).deleteById(1L);
    }

    @Test
    void excluirDeveRetornarFalsoParaLivroInexistente() {
        when(livroRepository.existsById(99L)).thenReturn(false);

        boolean resultado = livroService.excluir(99L);

        assertFalse(resultado);
        verify(livroRepository, never()).deleteById(any());
    }

    private Livro livro() {
        Livro livro = new Livro();
        livro.setId(1L);
        livro.setTitulo("Dom Casmurro");
        livro.setAutor("Machado de Assis");
        livro.setCodigoIsbn("9788535902778");
        livro.setPreco(59.9);
        livro.setAnoPublicacao(LocalDate.of(1899, 1, 1));
        return livro;
    }

}
