package com.smart.serve.mapper;

import com.smart.serve.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {
    int insert(Product product);
    Product findById(Long id);
    Product findByCreemProductId(String creemProductId);
    List<Product> findAllActive();
    int update(Product product);
}
