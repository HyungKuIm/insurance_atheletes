package com.oraclejava.insurance_atheletes.controller;

import com.oraclejava.insurance_atheletes.dto.ProductResponse;
import com.oraclejava.insurance_atheletes.entity.Products;
import com.oraclejava.insurance_atheletes.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductApiController {

    private final ProductService productService;

    @GetMapping
    public List<ProductResponse> getProducts() {
        return productService.findAllProducts();
    }

    @GetMapping("{id}")
    public ProductResponse getProduct(@PathVariable("id") Long id) {
        return productService.findProductById(id);
    }
}
