package com.deverick.orderflow.repository;

import com.deverick.orderflow.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/*
* Spring Data genera automáticamente la implementación de métodos como:

save
findById
findAll
existsBySkuIgnoreCase

La interfaz de repositorio evita escribir manualmente un DAO para las operaciones comunes.
* */
public interface ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(
            String sku,
            UUID id
    );

    Page<Product> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    Page<Product> findByActive(
            boolean active,
            Pageable pageable
    );

    Page<Product> findByNameContainingIgnoreCaseAndActive(
            String name,
            boolean active,
            Pageable pageable
    );
}
