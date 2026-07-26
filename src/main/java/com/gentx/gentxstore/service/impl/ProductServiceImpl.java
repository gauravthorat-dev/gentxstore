

package com.gentx.gentxstore.service.impl;

import com.gentx.gentxstore.model.Product;
import com.gentx.gentxstore.repository.ProductRepository;
import com.gentx.gentxstore.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.util.ObjectUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public Product saveProduct(Product product) {
        // You can add validation logic here before saving
        return productRepository.save(product);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Boolean deleteProduct(Integer id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()) {
            productRepository.delete(product.get());
            return true;
        }
        return false;
    }

    @Override
    public Product getProductById(Integer id) {
        Optional<Product> product = productRepository.findById(id);
        return product.orElse(null);  // Return null if product is not found
    }

    @Override
    public Product updateProduct(Product product, MultipartFile image) throws IOException {

        Product dbProduct = getProductById(product.getId());

        if (dbProduct == null) {
            return null;  // Return null if the product doesn't exist
        }

        String imageName = image.isEmpty() ? dbProduct.getImage() : image.getOriginalFilename();

        // Update the product fields
        dbProduct.setTitle(product.getTitle());
        dbProduct.setDescription(product.getDescription());
        dbProduct.setCategory(product.getCategory());
        dbProduct.setPrice(product.getPrice());
        dbProduct.setStock(product.getStock());
        dbProduct.setImage(imageName);
        dbProduct.setIsActive(product.getIsActive());
        dbProduct.setDiscount(product.getDiscount());

        Double discount=product.getPrice()*(product.getDiscount()/100.0);
        Double discountPrice = product.getPrice()-discount;
        dbProduct.setDiscountPrice(discountPrice);

        // Save the updated product in the database
        Product updatedProduct = productRepository.save(dbProduct);

        if (updatedProduct != null && !image.isEmpty()) {
            // Image upload logic
            String directoryName = "product_img";  // Or specify any directory you prefer
            File saveDirectory = new ClassPathResource("static/img/" + directoryName).getFile();

            // Ensure the directory exists
            if (!saveDirectory.exists()) {
                saveDirectory.mkdirs();
            }

            // Define the file path to save the image
            Path path = Paths.get(saveDirectory.getAbsolutePath(), imageName);

            // Copy the file to the specified path
            Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

            // After saving the file, update the product image name
            dbProduct.setImage(imageName);
            updatedProduct = productRepository.save(dbProduct);  // Save again with the updated image name
        }

        return updatedProduct;
    }

    @Override
    public List<Product> getAllActiveProducts(String category) {
        List<Product> products = null;
        if (category == null || category.trim().isEmpty()){
//        if(ObjectUtils.isBlank(category)){

            products = productRepository.findByIsActiveTrue();
        }else {

            products = productRepository.findByCategoryAndIsActiveTrue(category); // Filter active products by category


            // products = productRepository.findByCategory(category);
        }

        return products;
    }
}
