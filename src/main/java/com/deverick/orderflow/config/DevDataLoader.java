package com.deverick.orderflow.config;

import com.deverick.orderflow.entity.Inventory;
import com.deverick.orderflow.entity.Product;
import com.deverick.orderflow.repository.InventoryRepository;
import com.deverick.orderflow.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("dev")
public class DevDataLoader implements CommandLineRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DevDataLoader.class);

    private static final List<SeedProduct> PRODUCTS = List.of(
            new SeedProduct("NOTEBOOK-001", "Notebook profesional", "Notebook para desarrollo", "1299990.00", 15),
            new SeedProduct("MONITOR-001", "Monitor 27 pulgadas", "Monitor IPS QHD", "349990.00", 25),
            new SeedProduct("KEYBOARD-001", "Teclado mecánico", "Teclado mecánico retroiluminado", "89990.00", 40)
    );

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public DevDataLoader(ProductRepository productRepository, InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        int createdProducts = 0;
        int createdInventories = 0;

        for (SeedProduct seed : PRODUCTS) {
            Product product = productRepository.findBySkuIgnoreCase(seed.sku()).orElse(null);

            if (product == null) {
                product = productRepository.save(createProduct(seed));
                createdProducts++;
            }

            if (inventoryRepository.findByProductId(product.getId()).isEmpty()) {
                Inventory inventory = new Inventory(product);
                inventory.increase(seed.initialStock());
                inventoryRepository.save(inventory);
                createdInventories++;
            }
        }

        LOGGER.info(
                "Carga de datos dev finalizada: {} productos y {} inventarios creados",
                createdProducts,
                createdInventories
        );
    }

    private Product createProduct(SeedProduct seed) {
        return Product.builder()
                .sku(seed.sku())
                .name(seed.name())
                .description(seed.description())
                .price(new BigDecimal(seed.price()))
                .active(true)
                .build();
    }

    private record SeedProduct(
            String sku,
            String name,
            String description,
            String price,
            int initialStock
    ) {
    }
}
