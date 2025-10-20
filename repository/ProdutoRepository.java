package com.generation.lojadegames.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.generation.lojadegames.model.Produto;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findAllByNomeContainingIgnoreCase(String nome);

    // produtos com preco maior que x em ordem crescente pelo preco
    List<Produto> findAllByPrecoGreaterThanOrderByPrecoAsc(Double preco);

    // produtos com preco menor que x em ordem decrescente pelo preco
    
    List<Produto> findAllByPrecoLessThanOrderByPrecoDesc(Double preco);
}