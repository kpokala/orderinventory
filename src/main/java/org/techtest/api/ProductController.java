package org.techtest.api;

import org.techtest.api.dto.CreateProductRequest;
import org.techtest.domain.Product;
import org.techtest.persistence.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductRepository repo;
    public ProductController(ProductRepository repo) { this.repo = repo; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody CreateProductRequest rq) {
        Product p = new Product(rq.sku, rq.name, rq.price, rq.availableQuantity);
        return repo.save(p);
    }

    @GetMapping("/{sku}")
    public Product getBySku(@PathVariable String sku) {
        return repo.findBySku(sku).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }
}
