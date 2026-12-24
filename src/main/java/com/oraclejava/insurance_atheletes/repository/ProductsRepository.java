package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Products;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductsRepository extends JpaRepository<Products, Long> {

    /** 상품 선택 목록 (보험사 fetch join, 유형·상품명 순) */
    @Query("select p from Products p join fetch p.companies order by p.productType, p.productName")
    List<Products> findAllWithCompany();

    // 고객 상품목록 출력
    @Query("""
        select p
        from Products p 
        left join fetch p.companies    
        left join fetch p.items
        where p.active = true   
        order by p.productType, p.productName
    """)
    List<Products> findAllProducts();
}
