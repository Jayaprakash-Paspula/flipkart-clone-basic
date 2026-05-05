package com.example.flipkartclone.controller;

import com.example.flipkartclone.entity.User;
import com.example.flipkartclone.service.AuthService;
import com.example.flipkartclone.service.CategoryService;
import com.example.flipkartclone.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/")
public class WebController {
    private static final Logger logger = LoggerFactory.getLogger(WebController.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public String home(Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        logger.info("Loading home page");
        Pageable pageable = PageRequest.of(page, size);
        Page<?> products = productService.getAllProducts(pageable);
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAuthenticated", isUserAuthenticated());
        return "home";
    }

    @GetMapping("/home")
    public String homePage(Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return home(model, page, size);
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        logger.info("Loading product detail page for id: {}", id);
        model.addAttribute("product", productService.getProductById(id));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAuthenticated", isUserAuthenticated());
        return "product-detail";
    }

    @GetMapping("/category/{categoryId}")
    public String categoryProducts(@PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        logger.info("Loading products for category: {}", categoryId);
        Pageable pageable = PageRequest.of(page, size);
        Page<?> products = productService.getProductsByCategory(categoryId, pageable);
        model.addAttribute("products", products);
        model.addAttribute("category", categoryService.getCategoryById(categoryId));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAuthenticated", isUserAuthenticated());
        return "category-products";
    }

    @GetMapping("/login")
    public String login(Model model) {
        logger.info("Loading login page");
        model.addAttribute("categories", categoryService.getAllCategories());
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        logger.info("Loading register page");
        model.addAttribute("categories", categoryService.getAllCategories());
        return "register";
    }

    @GetMapping("/cart")
    public String cart(Model model) {
        logger.info("Loading cart page");
        checkAuthentication();
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAuthenticated", true);
        return "cart";
    }

    @GetMapping("/checkout")
    public String checkout(Model model) {
        logger.info("Loading checkout page");
        checkAuthentication();
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAuthenticated", true);
        return "checkout";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        logger.info("Loading orders page");
        checkAuthentication();
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAuthenticated", true);
        return "orders";
    }

    @GetMapping("/search")
    public String search(@RequestParam String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        logger.info("Searching products with query: {}", query);
        Pageable pageable = PageRequest.of(page, size);
        Page<?> products;

        if (categoryId != null) {
            products = productService.searchProductsByCategory(query, categoryId, pageable);
        } else {
            products = productService.searchProducts(query, pageable);
        }

        model.addAttribute("products", products);
        model.addAttribute("searchQuery", query);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("isAuthenticated", isUserAuthenticated());
        return "search-results";
    }

    private boolean isUserAuthenticated() {
        return SecurityContextHolder.getContext().getAuthentication() != null &&
               !SecurityContextHolder.getContext().getAuthentication().getPrincipal().equals("anonymousUser");
    }

    private void checkAuthentication() {
        if (!isUserAuthenticated()) {
            throw new RuntimeException("User must be authenticated");
        }
    }
}

