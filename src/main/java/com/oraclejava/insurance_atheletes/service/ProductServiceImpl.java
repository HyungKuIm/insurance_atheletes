package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.CoverageItemResponse;
import com.oraclejava.insurance_atheletes.dto.ProductResponse;
import com.oraclejava.insurance_atheletes.entity.Products;
import com.oraclejava.insurance_atheletes.repository.ProductsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService{

    private final ProductsRepository productsRepository;


    @Override
    public List<ProductResponse> findAllProducts() {
        return productsRepository.findAllProducts()
                .stream()
                .limit(3)
                .map(p -> new ProductResponse(
                        p.getProductId(),
                        p.getProductName(),
                        p.getProductType(),
                        p.getBasePremium(),
                        p.isActive(),
                        p.getCompanies() != null
                            ? p.getCompanies().getCompanyName()
                                : null, null
//                        p.getItems()
//                                .stream()
//                                .map(item -> new CoverageItemResponse(
//                                        item.getCoverageId(),
//                                        item.getCoverageName(),
//                                        item.getCoverageLimit()
//                                ))
//                                .toList()
                        ))
                .toList();

    }

    @Override
    public ProductResponse findProductById(Long id) {
        Optional<Products> productsOptional = productsRepository.findById(id);
        if (productsOptional.isPresent()) {
            return new ProductResponse(
                    productsOptional.get().getProductId(),
                    productsOptional.get().getProductName(),
                    productsOptional.get().getProductType(),
                    productsOptional.get().getBasePremium(),
                    productsOptional.get().isActive(),
                    productsOptional.get().getCompanies().getCompanyName(),
                    productsOptional.get().getItems()
                            .stream()
                            .map(item -> new CoverageItemResponse(
                                    item.getCoverageId(),
                                    item.getCoverageName(),
                                    item.getCoverageLimit()
                            ))
                            .toList()

            );
        } else {
            return null;
        }
    }
}
