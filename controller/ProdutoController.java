package com.generation.lojadegames.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.generation.lojadegames.model.Produto;
import com.generation.lojadegames.repository.ProdutoRepository;
import com.generation.lojadegames.repository.CategoriaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/produtos")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ProdutoController {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository; // <-- injeção necessária

    @GetMapping
    public ResponseEntity<List<Produto>> getAll() {
        return ResponseEntity.ok(produtoRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> getById(@PathVariable Long id) {
        return produtoRepository.findById(id)
                .map(resposta -> ResponseEntity.ok(resposta))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/nome/{nome}")
    public ResponseEntity<List<Produto>> getAllByNome(@PathVariable String nome) {
        return ResponseEntity.ok(produtoRepository.findAllByNomeContainingIgnoreCase(nome));
    }

    @PostMapping
    public ResponseEntity<Produto> post(@Valid @RequestBody Produto produto) {
        // Ignore id enviado no POST (garante criação)
        produto.setId(null);

        // Validar categoria antes de salvar
        if (produto.getCategoria() == null || produto.getCategoria().getId() == null
                || !categoriaRepository.existsById(produto.getCategoria().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoria não existe!");
        }

        Produto novo = produtoRepository.save(produto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @PutMapping
    public ResponseEntity<Produto> put(@Valid @RequestBody Produto produto) {
        // Verifica se o produto existe
        if (produto.getId() == null || !produtoRepository.existsById(produto.getId())) {
            return ResponseEntity.notFound().build();
        }

        // Validar categoria antes de atualizar
        if (produto.getCategoria() == null || produto.getCategoria().getId() == null
                || !categoriaRepository.existsById(produto.getCategoria().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoria não existe!");
        }

        Produto atualizado = produtoRepository.save(produto);
        return ResponseEntity.ok(atualizado);
    }
 // GET /produtos/maiores/{preco}  -> retorna produtos com preco > preco em ordem crescente
    @GetMapping("/maiores/{preco}")
    public ResponseEntity<List<Produto>> getProdutosMaioresQue(@PathVariable Double preco) {
        List<Produto> lista = produtoRepository.findAllByPrecoGreaterThanOrderByPrecoAsc(preco);
        if (lista.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(lista);
    }

    // GET /produtos/menores/{preco}  -> retorna produtos com preco < preco em ordem decrescente
    @GetMapping("/menores/{preco}")
    public ResponseEntity<List<Produto>> getProdutosMenoresQue(@PathVariable Double preco) {
        List<Produto> lista = produtoRepository.findAllByPrecoLessThanOrderByPrecoDesc(preco);
        if (lista.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(lista);
    }
}