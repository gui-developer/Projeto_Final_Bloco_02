package com.generation.farmacia.controller;

import com.generation.farmacia.model.Produto;
import com.generation.farmacia.repository.CategoriaRepository;
import com.generation.farmacia.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/produtos")

@CrossOrigin(origins = "*", allowedHeaders = "*")

public class ProdutoController {

        @Autowired
        private CategoriaRepository categoriaRepository;

        @Autowired
        private ProdutoRepository produtoRepository;

        @GetMapping
        public ResponseEntity<List<Produto>> getAll() {
            return ResponseEntity.ok(produtoRepository.findAll());
        }


        @GetMapping("/{id}")
        public ResponseEntity<Produto> getById(@PathVariable Long id) {
            return produtoRepository.findById(id)
                    // se encontrou, devolve 200 OK com a categoria no corpo
                    .map(resposta -> ResponseEntity.ok(resposta))
                    // se não encontrou, devolve 404 Not Found (corpo vazio)
                    .orElse(ResponseEntity.notFound().build());
        }


        @GetMapping("/nome/{nome}")
        public ResponseEntity<List<Produto>> getByNome(@PathVariable String nome) {
            return ResponseEntity.ok(produtoRepository.findAllByNomeContainingIgnoreCase(nome));
        }


        @PostMapping
        public ResponseEntity<Produto> post(@Valid @RequestBody Produto produto) {
            produto.setId(null);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(produtoRepository.save(produto));
        }

        @PutMapping
        public ResponseEntity<Produto> put(@Valid @RequestBody Produto produto) {
            return produtoRepository.findById(produto.getId())
                    .map(resposta -> ResponseEntity.status(HttpStatus.OK)
                            .body(produtoRepository.save(produto)))
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        }

        @ResponseStatus(HttpStatus.NO_CONTENT)
        @DeleteMapping("/{id}")
        public void delete(@PathVariable Long id) {
            Optional<Produto> produto = produtoRepository.findById(id);
            if (produto.isEmpty())
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            produtoRepository.deleteById(id);
        }
}
