package com.gentx.gentxstore.service;

import com.gentx.gentxstore.model.Product;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductService {

    public Product saveProduct(Product product);

    public List<Product> getAllProducts();

    public Boolean deleteProduct(Integer id);

    // Add this method to retrieve a product by its ID
    public Product getProductById(Integer id);

    public  Product updateProduct(Product product, MultipartFile file) throws IOException;

    public List<Product> getAllActiveProducts(String category);



}
