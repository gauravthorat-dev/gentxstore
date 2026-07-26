package com.gentx.gentxstore.controller;

import com.gentx.gentxstore.model.Category;
import com.gentx.gentxstore.model.Product;
import com.gentx.gentxstore.model.UserDtls;
import com.gentx.gentxstore.service.CartService;
import com.gentx.gentxstore.service.CategoryService;
import com.gentx.gentxstore.service.ProductService;
import com.gentx.gentxstore.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Controller
public class HomeController {
    private static final Integer UserDtls = null;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private CartService cartService;

    @ModelAttribute
    public void getUserDetails(Principal p , Model m){

        if (p!=null) {

            String email = p.getName();
            UserDtls userDtls = userService.getUserByEmail(email);
            m.addAttribute("user", userDtls);

            Integer countCart = cartService.getCountCart(userDtls.getId());
            m.addAttribute("countCart",countCart);

        } 
        
        List<Category> allActiveCategory = categoryService.getAllActiveCategory();
        m.addAttribute("categorys", allActiveCategory);
    }

    @GetMapping("/")
public String index(Model m) {

    List<Category> allActiveCategory = categoryService.getAllActiveCategory().stream()
                                                    .sorted((c1, c2) -> Integer.compare(c2.getId(), c1.getId()))  // Use Integer.compare() instead of compareTo
                                                    .limit(6)
                                                    .collect(Collectors.toList());

    // Sort by ID in descending order without using compareTo for primitive types
    List<Product> allActiveProducts = productService.getAllActiveProducts("").stream()
                                                    .sorted((p1, p2) -> Integer.compare(p2.getId(), p1.getId()))  // Use Integer.compare() instead of compareTo
                                                    .limit(8)
                                                    .collect(Collectors.toList());

    m.addAttribute("category", allActiveCategory);
    m.addAttribute("products", allActiveProducts);
    
    return "index";
}




    // @GetMapping("/")
    // public String index(Model m) {

    //     List<Category> allActiveCategory = categoryService.getAllActiveCategory().stream().limit(6).toList();
    //     List<Product> allActiveProducts = productService.getAllActiveProducts("").stream()
    //     .sorted((p1,p2)->p2.getId().compareTo(p1.getId()))

    //     .limit(8).toList();


    //     m.addAttribute("category", allActiveCategory);
    //     m.addAttribute("products", allActiveProducts);
    //     return "index";

    // }

    @GetMapping("/signin")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    // @GetMapping("/products")
    // public String products(Model m, @RequestParam(value = "category", defaultValue = "") String category) {
    //     List<Category> categories = categoryService.getAllActiveCategory();
    //     List<Product> products = productService.getAllActiveProducts(category);
    //     m.addAttribute("categories", categories);
    //     m.addAttribute("products", products);
    //     m.addAttribute("paramValue", category);
    //     return "product";
    // }

    @GetMapping("/products")
    public String products(Model m, @RequestParam(value = "category", defaultValue = "") String category) {
    // Get all active categories to display in the filter
    List<Category> categories = categoryService.getAllActiveCategory();

    // Get products based on the selected category
    List<Product> products = productService.getAllActiveProducts(category);
    
    // Add categories, products, and the selected category to the model
    m.addAttribute("categories", categories);
    m.addAttribute("products", products);
    m.addAttribute("paramValue", category);  // Category filter value (for display purposes)
    
    return "product";  // The view to display products
}


    @GetMapping("/product/{id}")
    public String product(@PathVariable int id, Model m) {
        Product productById = productService.getProductById(id);
        m.addAttribute("product", productById);
        return "view_product";
    }


    @PostMapping("/saveUser")
    public String saveUser(@ModelAttribute UserDtls user, @RequestParam("img") MultipartFile file, HttpSession session) throws IOException {

        // Generate a unique filename using UUID to avoid file name conflicts
        String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();

        user.setProfileImage(imageName);
        // Call userService.saveUser and get the saved user object
        UserDtls savedUser = userService.saveUser(user);  // Assuming saveUser returns a UserDetails object
        if (savedUser != null) {  // If the user was saved successfully (savedUser is not null), proceed with file handling
            if (!file.isEmpty()) {
                // Get the path to save the image (Ensure the directory exists)
                File saveFile = new ClassPathResource("static/img").getFile();
                File profileImgDir = new File(saveFile.getAbsolutePath() + File.separator + "profile_img");

                // Ensure the directory exists
                if (!profileImgDir.exists()) {
                    profileImgDir.mkdirs();  // Create directory if it doesn't exist
                }

                // Define the path to save the image
                Path path = Paths.get(profileImgDir.getAbsolutePath() + File.separator + imageName);

                // Delete the existing file if it already exists
                if (Files.exists(path)) {
                    Files.delete(path);  // Delete existing file before copying the new one
                }
                // System.out.println(path);

                // Copy the file to the desired location
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            }

            // Set success message in session
            session.setAttribute("success", "Registered successfully !!!");
        } else {
            // If saving the user failed (savedUser is null), set error message in session
            session.setAttribute("errorMsg", "Failed to save user");
        }

        return "redirect:/register";  // Redirect to another page (e.g., user profile or home page)
    }


    // @GetMapping("/category")
    // public String getActiveCategory(Model m){

    // }
}


