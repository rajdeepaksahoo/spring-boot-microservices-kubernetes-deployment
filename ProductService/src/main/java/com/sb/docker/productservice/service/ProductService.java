package com.sb.docker.productservice.service;

import com.sb.docker.productservice.bo.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final List<Product> productList;

    public ProductService() {
        this.productList = new ArrayList<>();
    }

    public Product getProductById(Long id) {
        return productList.stream().filter(product -> product.getId().equals(id)).findFirst().orElse(null);
    }

    public List<Product> getProductList() {
        return productList;
    }

    public boolean ifProductAvailable(Long id) {
        return productList.stream().anyMatch(product -> product.getId().equals(id));
    }
}
