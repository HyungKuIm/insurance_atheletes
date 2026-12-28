package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    List<ProductResponse> findAllProducts();

    ProductResponse findProductById(Long id);
}
