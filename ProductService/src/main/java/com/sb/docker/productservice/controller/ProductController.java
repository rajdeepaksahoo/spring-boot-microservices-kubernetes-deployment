package com.sb.docker.productservice.controller;

import com.sb.docker.productservice.bo.Product;
import com.sb.docker.productservice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/{productId}")
    public ResponseEntity<Product> getProduct(
            @PathVariable Long productId) {

        Product product = new Product();

        return new ResponseEntity<>(product, HttpStatus.OK);
    }

    @GetMapping("/")
    public ResponseEntity<List<Product>> getAllProduct() {

        List<Product> products = new ArrayList<>();

        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/ifProductAvailable/{productId}")
    public ResponseEntity<Boolean> ifProductAvailable(
            @PathVariable Long productId) {

        return new ResponseEntity<>(
                productService.ifProductAvailable(productId),
                HttpStatus.OK
        );
    }
}