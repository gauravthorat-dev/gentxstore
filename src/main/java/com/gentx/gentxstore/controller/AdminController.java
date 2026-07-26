package com.gentx.gentxstore.controller;

import com.gentx.gentxstore.model.Category;
import com.gentx.gentxstore.model.Product;
import com.gentx.gentxstore.model.ProductOrder;
import com.gentx.gentxstore.model.UserDtls;
import com.gentx.gentxstore.service.CartService;
import com.gentx.gentxstore.service.CategoryService;
import com.gentx.gentxstore.service.OrderService;
import com.gentx.gentxstore.service.ProductService;
import com.gentx.gentxstore.service.UserService;
import com.gentx.gentxstore.util.OrderStatus;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.util.ObjectUtils;

import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;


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

    // Constructor-based dependency injection
    // @Autowired
    // public AdminController(CategoryService categoryService) {
    //     this.categoryService = categoryService;
    // }

    @GetMapping("/")
    public String index() {
        return "admin/index";
    }

    @GetMapping("/loadAddProduct")
    public String loadAddProduct(Model m) {
        List<Category> categories = categoryService.getAllCategory();
        m.addAttribute("categories", categories);
        return "admin/add_product";
    }

    @GetMapping("/category")
    public String category(Model m) {
        m.addAttribute("categories", categoryService.getAllCategory());
        return "admin/category";
    }

    @PostMapping("/saveCategory")
    public String saveCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file, HttpSession session) {
        try {
            // Set the image name for the category
            String imageName = (file != null && !file.isEmpty()) ? file.getOriginalFilename() : "default.jpg";
            category.setImageName(imageName);

            // Check if category already exists
            if (categoryService.existCategory(category.getName())) {
                session.setAttribute("errorMsg", "Category name already exists");
                return "redirect:/admin/category";
            } else {
                // Save the category
                Category savedCategory = categoryService.saveCategory(category);

                if (savedCategory == null) {
                    session.setAttribute("errorMsg", "Not saved: Internal server error");
                    return "redirect:/admin/category";
                } else {
                    // Save the image to the file system
                    saveImageToFileSystem(file, "category_img", savedCategory.getImageName());
                    session.setAttribute("success", "Saved successfully");
                    return "redirect:/admin/category";
                }
            }
        } catch (Exception e) {
            session.setAttribute("errorMsg", "File upload failed: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/admin/category";
        }
    }
//
//    @GetMapping("/deleteCategory/{id}")
//    public String deleteCategory(@PathVariable int id,HttpSession session){
//
//        Boolean category = categoryService.deleteCategory(id);
//        if (deleteCategory){
//            session.setAttribute("success","category delete success");
//        }else {
//            session.setAttribute("errorMsg","something wrong on server");
//        }
//
//        return "redirect:/admin/category";
//    }

    @GetMapping("/deleteCategory/{id}")
    public String deleteCategory(@PathVariable int id, HttpSession session) {
        Boolean result = categoryService.deleteCategory(id); // store result of deletion

        if (result) {
            session.setAttribute("success", "Category delete success");
        } else {
            session.setAttribute("errorMsg", "Something went wrong on the server");
        }

        return "redirect:/admin/category";
    }

    @PostMapping("/updateCategory")
    public String updateCategory(@ModelAttribute Category category,
                                 @RequestParam("file") MultipartFile file,
                                 HttpSession session) throws IOException {

        // Retrieve the existing category from the database
        Category oldCategory = categoryService.getCategoryById(category.getId());

        // Determine the image name: if a file is provided, use the new file name; otherwise, retain the old image name
        String imageName = file.isEmpty() ? oldCategory.getImageName() : file.getOriginalFilename();

        // Update the old category with the new values
        oldCategory.setName(category.getName());
        oldCategory.setIsActive(category.getIsActive());
        oldCategory.setImageName(imageName);

        // Save the updated category
        Category updatedCategory = categoryService.saveCategory(oldCategory);

        // Check if the category was successfully updated
        if (updatedCategory != null) {

            // If a new file is uploaded, save it in the static directory
            if (!file.isEmpty()) {
                File saveFile = new ClassPathResource("static/img").getFile();
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img" + File.separator
                        + file.getOriginalFilename());

                // Copy the uploaded file to the destination path
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            }

            // Set success message in session
            session.setAttribute("success", "Category update success");
        } else {
            // If category update failed, set error message in session
            session.setAttribute("errorMsg", "Something went wrong on the server");
        }

        // Redirect back to the edit category page
        return "redirect:/admin/loadEditCategory/" + category.getId();
    }

    @GetMapping("/loadEditCategory/{id}")
    public String loadEditCategory(@PathVariable int id, Model model, HttpSession session) {
        Category category = categoryService.getCategoryById(id);

        if (category == null) {
            session.setAttribute("errorMsg", "Category not found");
            return "redirect:/admin/category"; // Redirect if category is not found
        }

        model.addAttribute("category", category);
        return "admin/edit_category"; // Make sure this view exists (edit_category.html)
    }





    @PostMapping("/saveProduct")
    public String saveProduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile image, HttpSession session) {
        try {
            // Set the image name for the product
            String imageName = image.isEmpty() ? "default.jpg" : image.getOriginalFilename();
            product.setImage(imageName);

            // Set the default discount and discount price
            product.setDiscount(0);
            product.setDiscountPrice(product.getPrice());

            // Save the product
            Product savedProduct = productService.saveProduct(product);

            if (savedProduct != null) {
                // Save the product image to the file system
                saveImageToFileSystem(image, "product_img", product.getImage());
                session.setAttribute("success", "Product saved successfully");
            } else {
                session.setAttribute("errorMsg", "Something went wrong on the server");
            }
        } catch (IOException e) {
            session.setAttribute("errorMsg", "File upload failed: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/admin/loadAddProduct";
    }

    @GetMapping("/products")
    public String loadViewProduct(Model m) {
        m.addAttribute("products",productService.getAllProducts());
        return "admin/products";
    }

//    @GetMapping("/deleteProduct/{id}")
//    public String deleteProduct(@PathVariable int id,HttpSession session) {
//        Boolean deleteProduct = productService.deleteProduct(id);
//        if (deleteProduct){
//            session.setAttribute("success","product delete successed");
//        }else {
//            session.setAttribute("errorMsg","something wrong on server");
//        }
//        return "admin/products";
//    }



    private void saveImageToFileSystem(MultipartFile file, String directoryName, String imageName) throws IOException {
        if (file != null && !file.isEmpty()) {
            // Define the base directory (static/img)
            File baseDirectory = new ClassPathResource("static/img").getFile();

            // Define the specific directory (category_img, product_img, etc.)
            File saveDirectory = new File(baseDirectory, directoryName);

            // Ensure the directory exists; if not, create it
            if (!saveDirectory.exists()) {
                saveDirectory.mkdirs();
            }

            // Define the path for the image
            Path path = Paths.get(saveDirectory.getAbsolutePath(), imageName);

            // Copy the file to the specified path
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @GetMapping("/deleteProduct/{id}")
    public String deleteProduct(@PathVariable int id, HttpSession session) {
        Boolean deleteProduct = productService.deleteProduct(id);
        if (deleteProduct) {
            session.setAttribute("success", "Product deleted successfully");
        } else {
            session.setAttribute("errorMsg", "Something went wrong on the server");
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/editProduct/{id}")
    public String editProduct(@PathVariable int id, Model m) {
        m.addAttribute("product", productService.getProductById(id));
        m.addAttribute("categories", categoryService.getAllCategory());

        return "admin/edit_product";
    }

    @PostMapping("/updateProduct")
    public String updateProduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile image, HttpSession session, Model m) throws IOException {


        if (product.getDiscount() < 0 || product.getDiscount() > 100) {

            session.setAttribute("success", "invalid discount");
        } else {


            // Call the updateProduct method from the service layer
            Product updateProduct = productService.updateProduct(product, image);

            if (updateProduct != null) {
                session.setAttribute("success", "Product update successful");
            } else {
                session.setAttribute("errorMsg", "Something went wrong on the server");
            }
        }
        // Return the view
        return "redirect:/admin/editProduct/" + product.getId();
    }

    @GetMapping("/users")
    public String getAllUsers(Model m) {

        List<UserDtls> users = userService.getUsers("ROLE_USER");
        m.addAttribute("users", users);
        return "/admin/users" ;
    }

    @GetMapping("/updateSts")
	public String updateUserAccountStatus(@RequestParam Boolean status, @RequestParam Integer id, HttpSession session) {
		Boolean f = userService.updateAccountStatus(id, status);
		if (f) {
			session.setAttribute("success", "Account Status Updated !!");
		} else {
			session.setAttribute("errorMsg", "Something wrong on server !!");
		}
		return "redirect:/admin/users";
	}

    @GetMapping("/orders")
    public String getAllOreders(Model m) {

        List<ProductOrder> allOrders = orderService.getAllOrders();
        m.addAttribute("orders", allOrders);
        return "/admin/orders" ;
    }

    @PostMapping("/update-order-status")
    public String updateOrderStatus(@RequestParam Integer id,@RequestParam Integer st, HttpSession session) {

        OrderStatus[] values = OrderStatus.values();
        String status = null;

        for(OrderStatus orderSt : values){

            if (orderSt.getId().equals(st)) {

                status = orderSt.getName();

            }
        }

        Boolean updateOrder = orderService.updateOrderStatus(id, status);

        if (updateOrder) {

            session.setAttribute("success", "Status Updated !!!");

        } else {

            session.setAttribute("errorMsg", "Status not updated !!!");
            
        }

        
        return "redirect:/admin/orders";
    }


}

