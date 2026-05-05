package com.example.flipkartclone.init;

import com.example.flipkartclone.entity.Cart;
import com.example.flipkartclone.entity.Category;
import com.example.flipkartclone.entity.Product;
import com.example.flipkartclone.entity.User;
import com.example.flipkartclone.repository.CartRepository;
import com.example.flipkartclone.repository.CategoryRepository;
import com.example.flipkartclone.repository.ProductRepository;
import com.example.flipkartclone.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            loadData();
        }
    }

    private void loadData() {
        // Create Admin User
        User adminUser = User.builder()
                .email("admin@flipkart.com")
                .password(passwordEncoder.encode("admin123"))
                .firstName("Admin")
                .lastName("User")
                .phone("9999999999")
                .role(User.UserRole.ADMIN)
                .active(true)
                .build();
        userRepository.save(adminUser);

        // Create Regular Users
        User user1 = User.builder()
                .email("user@flipkart.com")
                .password(passwordEncoder.encode("user123"))
                .firstName("John")
                .lastName("Doe")
                .phone("8888888888")
                .address("123 Main St")
                .city("New York")
                .state("NY")
                .zipCode("10001")
                .role(User.UserRole.USER)
                .active(true)
                .build();
        userRepository.save(user1);

        // Create categories
        Category electronics = Category.builder()
                .name("Electronics")
                .slug("electronics")
                .description("Electronic devices and gadgets")
                .active(true)
                .build();
        categoryRepository.save(electronics);

        Category fashion = Category.builder()
                .name("Fashion")
                .slug("fashion")
                .description("Clothing and apparel")
                .active(true)
                .build();
        categoryRepository.save(fashion);

        Category books = Category.builder()
                .name("Books")
                .slug("books")
                .description("Books and reading materials")
                .active(true)
                .build();
        categoryRepository.save(books);

        Category home = Category.builder()
                .name("Home & Kitchen")
                .slug("home-kitchen")
                .description("Home and kitchen appliances")
                .active(true)
                .build();
        categoryRepository.save(home);

        // Create products for Electronics
        Product laptop = Product.builder()
                .name("Dell Inspiron 15 Laptop")
                .sku("DELL-INS-15")
                .description("Intel Core i5 Laptop with 8GB RAM and SSD")
                .price(BigDecimal.valueOf(899.99))
                .discount(BigDecimal.valueOf(99.99))
                .stockQuantity(50)
                .category(electronics)
                .imageUrl("https://via.placeholder.com/300x300?text=Laptop")
                .rating(4.5)
                .reviewCount(125)
                .active(true)
                .build();
        productRepository.save(laptop);

        Product phone = Product.builder()
                .name("iPhone 14 Pro")
                .sku("APPLE-IP14P")
                .description("Latest Apple iPhone with A16 Bionic chip")
                .price(BigDecimal.valueOf(1199))
                .discount(BigDecimal.valueOf(100))
                .stockQuantity(30)
                .category(electronics)
                .imageUrl("https://via.placeholder.com/300x300?text=iPhone")
                .rating(4.8)
                .reviewCount(500)
                .active(true)
                .build();
        productRepository.save(phone);

        Product headphones = Product.builder()
                .name("Sony WH-1000XM4 Headphones")
                .sku("SONY-WH1000")
                .description("Noise-cancelling wireless headphones")
                .price(BigDecimal.valueOf(349.99))
                .discount(BigDecimal.valueOf(50))
                .stockQuantity(80)
                .category(electronics)
                .imageUrl("https://via.placeholder.com/300x300?text=Headphones")
                .rating(4.6)
                .reviewCount(300)
                .active(true)
                .build();
        productRepository.save(headphones);

        // Create products for Fashion
        Product tshirt = Product.builder()
                .name("Cotton T-Shirt")
                .sku("TSH-COTTON-01")
                .description("100% cotton comfortable t-shirt")
                .price(BigDecimal.valueOf(19.99))
                .discount(BigDecimal.valueOf(5))
                .stockQuantity(200)
                .category(fashion)
                .imageUrl("https://via.placeholder.com/300x300?text=T-Shirt")
                .rating(4.2)
                .reviewCount(150)
                .active(true)
                .build();
        productRepository.save(tshirt);

        Product jeans = Product.builder()
                .name("Blue Denim Jeans")
                .sku("JEANS-DENIM-01")
                .description("Classic blue denim jeans")
                .price(BigDecimal.valueOf(59.99))
                .discount(BigDecimal.valueOf(10))
                .stockQuantity(150)
                .category(fashion)
                .imageUrl("https://via.placeholder.com/300x300?text=Jeans")
                .rating(4.5)
                .reviewCount(200)
                .active(true)
                .build();
        productRepository.save(jeans);

        // Create products for Books
        Product javaBook = Product.builder()
                .name("Effective Java")
                .sku("BOOK-JAVA-001")
                .description("3rd Edition by Joshua Bloch")
                .price(BigDecimal.valueOf(45.99))
                .discount(BigDecimal.ZERO)
                .stockQuantity(100)
                .category(books)
                .imageUrl("https://via.placeholder.com/300x300?text=Java+Book")
                .rating(4.9)
                .reviewCount(250)
                .active(true)
                .build();
        productRepository.save(javaBook);

        // Create products for Home & Kitchen
        Product coffeemaker = Product.builder()
                .name("Coffee Maker")
                .sku("COFFEE-MAKER-01")
                .description("Automatic coffee maker with timer")
                .price(BigDecimal.valueOf(79.99))
                .discount(BigDecimal.valueOf(15))
                .stockQuantity(60)
                .category(home)
                .imageUrl("https://via.placeholder.com/300x300?text=Coffee+Maker")
                .rating(4.4)
                .reviewCount(180)
                .active(true)
                .build();
        productRepository.save(coffeemaker);

        // Create cart for user
        Cart userCart = Cart.builder()
                .user(user1)
                .build();
        cartRepository.save(userCart);
    }
}

