package com.generation.farmacia.controller;

import com.generation.farmacia.model.Categoria;
import com.generation.farmacia.repository.CategoriaRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

// Marca a classe como Controller REST: os retornos dos métodos
// já viram o corpo da resposta HTTP (não precisa de View)
@RestController
// Define o caminho base de todos os endpoints dessa classe: /categorias
@RequestMapping("/categorias")
// Libera o acesso de qualquer origem (front-end externo, Insomnia, etc.)
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class CategoriaController {

    // Injeta automaticamente uma instância do Repository
    // (é o Spring quem cria e gerencia esse objeto pra gente)
    @Autowired
    private CategoriaRepository categoriaRepository;

    // GET /categorias -> lista todas as categorias cadastradas
    @GetMapping
    public ResponseEntity<List<Categoria>> getAll() {
        return ResponseEntity.ok(categoriaRepository.findAll());
    }

    // GET /categorias/{id} -> busca uma categoria específica pelo id
    @GetMapping("/{id}")
    public ResponseEntity<Categoria> getById(@PathVariable Long id) {
        return categoriaRepository.findById(id)
                // se encontrou, devolve 200 OK com a categoria no corpo
                .map(resposta -> ResponseEntity.ok(resposta))
                // se não encontrou, devolve 404 Not Found (corpo vazio)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /categorias/tipo/{tipo} -> lista categorias cujo "tipo"
    // contém o texto buscado, ignorando maiúscula/minúscula
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<Categoria>> getByTipo(@PathVariable String tipo) {
        return ResponseEntity.ok(categoriaRepository.findAllByTipoContainingIgnoreCase(tipo));
    }

    // POST /categorias -> cadastra uma nova categoria
    @PostMapping
    public ResponseEntity<Categoria> post(@Valid @RequestBody Categoria categorias) {
        // Garante que o id vem nulo, pra não sobrescrever um registro
        // existente por engano (o banco quem gera o id novo)
        categorias.setId(null);
        // Salva no banco e devolve 201 Created com o objeto salvo (já com id)
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoriaRepository.save(categorias));
    }

    // PUT /categorias -> atualiza uma categoria já existente
    @PutMapping
    public ResponseEntity<Categoria> put(@Valid @RequestBody Categoria categoria) {
        // Verifica se existe uma categoria com o id enviado no corpo
        return categoriaRepository.findById(categoria.getId())
                // se existe, salva as novas informações e devolve 200 OK
                .map(resposta -> ResponseEntity.status(HttpStatus.OK)
                        .body(categoriaRepository.save(categoria)))
                // se não existe esse id, devolve 404 Not Found
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // DELETE /categorias/{id} -> remove uma categoria pelo id
    @ResponseStatus(HttpStatus.NO_CONTENT) // define o status padrão de sucesso (204, sem corpo)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        // Verifica se o id existe antes de tentar deletar
        Optional<Categoria> tema = categoriaRepository.findById(id);
        // Se não existir, lança um erro 404 (interrompe o método aqui)
        if (tema.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        // Se existir, remove do banco
        categoriaRepository.deleteById(id);
    }
}