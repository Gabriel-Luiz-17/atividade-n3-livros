package com.atividade.livros.repository;

import com.atividade.livros.model.Livro;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class LivroRepositoryIntegrationTest {

    @Container
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4")
            .withDatabaseName("livros_integracao");

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private TestEntityManager entityManager;

    @DynamicPropertySource
    static void configurarBanco(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.datasource.driver-class-name", mysql::getDriverClassName);
        registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.MySQLDialect");
    }

    @Test
    void salvarDevePersistirLivroNoMySQL() {
        Livro salvo = livroRepository.save(livro("Dom Casmurro"));
        entityManager.flush();

        Livro encontrado = livroRepository.findById(salvo.getId()).orElseThrow();
        assertNotNull(encontrado.getId());
        assertEquals("Dom Casmurro", encontrado.getTitulo());
        assertEquals("Machado de Assis", encontrado.getAutor());
        assertEquals("9788535902778", encontrado.getCodigoIsbn());
        assertEquals(59.9, encontrado.getPreco());
        assertEquals(LocalDate.of(1899, 1, 1), encontrado.getAnoPublicacao());
    }

    @Test
    void buscarPorIdDeveRetornarLivroSalvoNoMySQL() {
        Livro salvo = livroRepository.save(livro("Dom Casmurro"));
        entityManager.flush();
        entityManager.clear();

        var resultado = livroRepository.findById(salvo.getId());

        assertTrue(resultado.isPresent());
        assertEquals(salvo.getId(), resultado.get().getId());
        assertEquals("Dom Casmurro", resultado.get().getTitulo());
    }

    @Test
    void listarDeveRetornarLivrosSalvosNoMySQL() {
        livroRepository.save(livro("Dom Casmurro"));
        livroRepository.save(livro("Memorial do Convento"));
        entityManager.flush();
        entityManager.clear();

        var resultado = livroRepository.findAll();

        assertEquals(2, resultado.size());
    }

    @Test
    void atualizarDeveAlterarLivroNoMySQL() {
        Livro salvo = livroRepository.save(livro("Dom Casmurro"));
        entityManager.flush();
        entityManager.clear();

        Livro encontrado = livroRepository.findById(salvo.getId()).orElseThrow();
        encontrado.setTitulo("Memorial do Convento");
        encontrado.setAutor("José Saramago");
        encontrado.setCodigoIsbn("9788535910224");
        encontrado.setPreco(74.5);
        encontrado.setAnoPublicacao(LocalDate.of(1982, 1, 1));
        livroRepository.save(encontrado);
        entityManager.flush();
        entityManager.clear();

        Livro atualizado = livroRepository.findById(salvo.getId()).orElseThrow();
        assertEquals("Memorial do Convento", atualizado.getTitulo());
        assertEquals("José Saramago", atualizado.getAutor());
        assertEquals("9788535910224", atualizado.getCodigoIsbn());
        assertEquals(74.5, atualizado.getPreco());
        assertEquals(LocalDate.of(1982, 1, 1), atualizado.getAnoPublicacao());
    }

    @Test
    void excluirDeveRemoverLivroDoMySQL() {
        Livro salvo = livroRepository.save(livro("Dom Casmurro"));
        entityManager.flush();
        entityManager.clear();

        livroRepository.deleteById(salvo.getId());
        entityManager.flush();
        entityManager.clear();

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
