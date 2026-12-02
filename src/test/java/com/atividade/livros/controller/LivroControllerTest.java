package com.atividade.livros.controller;

import com.atividade.livros.model.Livro;
import com.atividade.livros.service.LivroService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LivroController.class)
class LivroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LivroService livroService;

    @Test
    void postDeveCadastrarLivro() throws Exception {
        when(livroService.cadastrar(any(Livro.class))).thenReturn(livro());

        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Dom Casmurro","autor":"Machado de Assis",
                                "codigoIsbn":"9788535902778","preco":59.9,
                                "anoPublicacao":"1899-01-01"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Dom Casmurro"));

        verify(livroService).cadastrar(any(Livro.class));
    }

    @Test
    void getDeveListarLivros() throws Exception {
        when(livroService.listar()).thenReturn(List.of(livro()));

        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Dom Casmurro"));

        verify(livroService).listar();
    }

    @Test
    void getPorIdDeveRetornarLivroExistente() throws Exception {
        when(livroService.buscarPorId(1L)).thenReturn(Optional.of(livro()));

        mockMvc.perform(get("/livros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.autor").value("Machado de Assis"));

        verify(livroService).buscarPorId(1L);
    }

    @Test
    void getPorIdDeveRetornarNotFoundParaLivroInexistente() throws Exception {
        when(livroService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/livros/99"))
                .andExpect(status().isNotFound());

        verify(livroService).buscarPorId(99L);
    }

    @Test
    void putDeveAtualizarLivroExistente() throws Exception {
        Livro atualizado = livro();
        atualizado.setTitulo("Memorial do Convento");
        when(livroService.atualizar(eq(1L), any(Livro.class))).thenReturn(Optional.of(atualizado));

        mockMvc.perform(put("/livros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Memorial do Convento","autor":"José Saramago",
                                "codigoIsbn":"9788535910224","preco":74.5,
                                "anoPublicacao":"1982-01-01"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Memorial do Convento"));

        verify(livroService).atualizar(eq(1L), any(Livro.class));
    }

    @Test
    void putDeveRetornarNotFoundParaLivroInexistente() throws Exception {
        when(livroService.atualizar(eq(99L), any(Livro.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/livros/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Livro Inexistente"}
                                """))
                .andExpect(status().isNotFound());

        verify(livroService).atualizar(eq(99L), any(Livro.class));
    }

    @Test
    void deleteDeveExcluirLivroExistente() throws Exception {
        when(livroService.excluir(1L)).thenReturn(true);

        mockMvc.perform(delete("/livros/1"))
                .andExpect(status().isNoContent());

        verify(livroService).excluir(1L);
    }

    @Test
    void deleteDeveRetornarNotFoundParaLivroInexistente() throws Exception {
        when(livroService.excluir(99L)).thenReturn(false);

        mockMvc.perform(delete("/livros/99"))
                .andExpect(status().isNotFound());

        verify(livroService).excluir(99L);
    }

    private @NonNull Livro livro() {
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
