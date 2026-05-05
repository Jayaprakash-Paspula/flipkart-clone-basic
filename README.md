# Flipkart Clone - Full-Stack E-Commerce Application

A comprehensive full-stack e-commerce web application built with Java Spring Boot backend and Thymeleaf frontend, featuring product management, shopping cart, order processing, and JWT authentication.

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-brightgreen)
![Java](https://img.shields.io/badge/Java-17-blue)
![Database](https://img.shields.io/badge/Database-H2%20%2F%20MySQL-orange)
![Frontend](https://img.shields.io/badge/Frontend-Thymeleaf%20%2B%20Bootstrap%205-purple)

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Running Locally](#running-locally)
- [Running with Docker](#running-with-docker)
- [API Documentation](#api-documentation)
- [Sample Data](#sample-data)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)

## Features

### User Features
- User registration and authentication (JWT-based)
- Product browsing and search
- Filter products by category
- Pagination support
- Shopping cart management (add, update, remove items)
- Order placement and checkout
- Order history tracking
- Responsive UI with Bootstrap 5

### Admin Features
- Product management (Create, Read, Update, Delete)
- Category management
- Order status management
- User management

### Technical Features
- REST API design
- JWT authentication and authorization
- Global exception handling
- Logging and monitoring
- Data validation
- Transaction management
- Pagination for large datasets
- Search and filter functionality

## Tech Stack

### Backend
- **Spring Boot 4.0.6** - Web framework
- **Spring Data JPA** - ORM
- **Spring Security** - Authentication & Authorization
- **JWT (jsonwebtoken)** - Token-based auth
- **Hibernate** - Database ORM
- **Lombok** - Code generation
- **ModelMapper** - DTO mapping

### Database
- **H2 Database** - Development
- **MySQL 8.0** - Production

### Frontend
- **Thymeleaf** - Server-side rendering
- **Bootstrap 5** - UI framework
- **HTML5 & CSS3** - Markup & Styling
- **JavaScript (Vanilla)** - Client-side logic
- **Fetch API** - AJAX requests

### DevOps
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration
- **Maven** - Build automation

## Project Structure

```
flipkart-clone/
├── src/
│   ├── main/
│   │   ├── java/com/example/flipkartclone/
│   │   │   ├── entity/              # JPA entities
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── repository/          # Spring Data repositories
│   │   │   ├── service/             # Business logic
│   │   │   ├── controller/          # REST & Web controllers
│   │   │   ├── security/            # JWT & Security config
│   │   │   ├── exception/           # Custom exceptions & handlers
│   │   │   ├── config/              # Configuration beans
│   │   │   ├── init/                # Data initialization
│   │   │   └── FlipkartCloneApplication.java
│   │   └── resources/
│   │       ├── templates/           # Thymeleaf templates
│   │       ├── static/
│   │       │   ├── css/             # Stylesheets
│   │       │   └── js/              # JavaScript files
│   │       └── application.properties
│   └── test/
├── pom.xml                          # Maven configuration
├── Dockerfile                       # Docker build configuration
├── docker-compose.yml               # Multi-container setup
└── README.md                        # Documentation

```

## Prerequisites

### For Local Development
- Java 17 or higher
- Maven 3.8+
- MySQL 8.0 (optional, H2 works out of the box)
- Git

### For Docker
- Docker 20.10+
- Docker Compose 1.29+

## Installation

### 1. Clone the Repository
```bash
git clone <repository-url>
cd flipkart-clone
```

### 2. Install Dependencies
```bash
mvn clean install
```

## Running Locally

### Option 1: Using H2 Database (Development)
This is the default configuration. The application starts with an in-memory H2 database with sample data.

```bash
mvn spring-boot:run
```

**Access the application:**
- Frontend: http://localhost:8080
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:flipkartdb`
  - Username: `sa`
  - Password: (leave empty)

### Option 2: Using MySQL (Development)

1. **Install MySQL:**
   ```bash
   # On macOS (using Homebrew)
   brew install mysql
   brew services start mysql

   # On Windows - Download from https://dev.mysql.com/downloads/mysql/
   ```

2. **Create Database:**
   ```sql
   CREATE DATABASE flipkartdb;
   CREATE USER 'flipkart'@'localhost' IDENTIFIED BY 'flipkart';
   GRANT ALL PRIVILEGES ON flipkartdb.* TO 'flipkart'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Run with MySQL Profile:**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
   ```

## Running with Docker

### Build and Run
```bash
# Build Docker image
docker build -t flipkart-clone .

# Run with docker-compose (includes MySQL)
docker-compose up -d
```

**Access the application:**
- Frontend: http://localhost:8080
- MySQL: localhost:3306

### Useful Docker Commands
```bash
# View logs
docker-compose logs -f app

# Stop containers
docker-compose down

# Remove all data
docker-compose down -v

# Rebuild images
docker-compose up -d --build
```

## API Documentation

### Authentication Endpoints

#### Register User
```bash
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "1234567890"
}

Response: 201 Created
{
  "token": "eyJhbGc...",
  "userId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}
```

#### Login User
```bash
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}

Response: 200 OK
{
  "token": "eyJhbGc...",
  "userId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}
```

### Products Endpoints

#### Get All Products (Paginated)
```bash
GET /api/products?page=0&size=12
Response: 200 OK
{
  "content": [...],
  "totalPages": 5,
  "totalElements": 50,
  "number": 0,
  "size": 12
}
```

#### Get Products by Category
```bash
GET /api/products/category/{categoryId}?page=0&size=12
Response: 200 OK
```

#### Search Products
```bash
GET /api/products/search?query=laptop&page=0&size=12
Response: 200 OK
```

#### Get Product Details
```bash
GET /api/products/{id}
Response: 200 OK
{
  "id": 1,
  "name": "Product Name",
  "price": 99.99,
  "description": "Product description",
  "imageUrl": "https://...",
  "rating": 4.5,
  "reviewCount": 100,
  "stockQuantity": 50
}
```

### Categories Endpoints

#### Get All Categories
```bash
GET /api/categories
Response: 200 OK
[
  {
    "id": 1,
    "name": "Electronics",
    "slug": "electronics",
    "description": "Electronic devices"
  }
]
```

### Cart Endpoints

#### Get Cart
```bash
GET /api/cart
Authorization: Bearer {token}
Response: 200 OK
{
  "id": 1,
  "userId": 1,
  "items": [...],
  "totalPrice": 299.99,
  "totalItems": 3
}
```

#### Add to Cart
```bash
POST /api/cart/add/{productId}?quantity=1
Authorization: Bearer {token}
Response: 200 OK
```

#### Update Cart Item
```bash
PUT /api/cart/update/{cartItemId}?quantity=2
Authorization: Bearer {token}
Response: 200 OK
```

#### Remove from Cart
```bash
DELETE /api/cart/remove/{cartItemId}
Authorization: Bearer {token}
Response: 200 OK
```

### Orders Endpoints

#### Place Order
```bash
POST /api/orders
Authorization: Bearer {token}
Content-Type: application/json

{
  "shippingAddress": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001"
}

Response: 201 Created
{
  "id": 1,
  "orderNumber": "ORD-1234567890-ABCD1234",
  "totalAmount": 299.99,
  "status": "PENDING",
  "createdAt": "2026-05-05T10:30:00"
}
```

#### Get User Orders
```bash
GET /api/orders?page=0&size=10
Authorization: Bearer {token}
Response: 200 OK
```

#### Get Order Details
```bash
GET /api/orders/{id}
Authorization: Bearer {token}
Response: 200 OK
```

#### Cancel Order
```bash
PUT /api/orders/{id}/cancel
Authorization: Bearer {token}
Response: 204 No Content
```

## Sample Data

The application automatically loads sample data on startup:

### Sample Users
1. **Admin User**
   - Email: `admin@flipkart.com`
   - Password: `admin123`
   - Role: ADMIN

2. **Regular User**
   - Email: `user@flipkart.com`
   - Password: `user123`
   - Role: USER

### Sample Products
- Dell Inspiron 15 Laptop (Electronics)
- iPhone 14 Pro (Electronics)
- Sony WH-1000XM4 Headphones (Electronics)
- Cotton T-Shirt (Fashion)
- Blue Denim Jeans (Fashion)
- Effective Java (Books)
- Coffee Maker (Home & Kitchen)

### Sample Categories
- Electronics
- Fashion
- Books
- Home & Kitchen

## Configuration

### Application Properties

#### Development (application.properties)
```properties
spring.jpa.hibernate.ddl-auto=create-drop
spring.datasource.url=jdbc:h2:mem:flipkartdb
spring.h2.console.enabled=true
```

#### Production (application-prod.properties)
```properties
spring.jpa.hibernate.ddl-auto=update
spring.datasource.url=jdbc:mysql://localhost:3306/flipkartdb
spring.datasource.username=flipkart
spring.datasource.password=flipkart
```

### JWT Configuration
- Secret Key: Configurable via `app.jwtSecret`
- Expiration: 24 hours (configurable via `app.jwtExpirationInMs`)

### Security
- CORS enabled for all origins
- CSRF protection disabled for REST API
- Stateless session management
- Role-based access control (RBAC)

## Troubleshooting

### Port Already in Use
```bash
# Kill process using port 8080
lsof -ti:8080 | xargs kill -9   # macOS/Linux
netstat -ano | findstr :8080    # Windows
```

### MySQL Connection Issues
```bash
# Check MySQL is running
mysql -u root -p

# Verify credentials in application-prod.properties
```

### Docker Issues
```bash
# Remove all containers and volumes
docker-compose down -v

# Rebuild everything
docker-compose up -d --build

# Check logs for errors
docker-compose logs -f
```

### H2 Console Access
If H2 console is not accessible:
1. Ensure `spring.h2.console.enabled=true` in properties
2. Clear browser cache
3. Try incognito/private mode

### Build Failures
```bash
# Clean build
mvn clean package

# Skip tests
mvn clean package -DskipTests

# Update dependencies
mvn dependency:tree
mvn dependency:resolve
```

## Performance Optimization

1. **Database Indexing**: Already configured for common queries
2. **Query Pagination**: All list endpoints support pagination
3. **Lazy Loading**: Relationships configured for lazy loading
4. **Caching**: Can be added via Spring Cache abstraction
5. **Connection Pooling**: HikariCP configured in production

## Security Considerations

1. Passwords are hashed using BCrypt
2. JWT tokens have expiration
3. Admin endpoints protected with role-based access
4. Input validation on all endpoints
5. SQL injection protection via JPA/Hibernate
6. CORS configured for production

## Future Enhancements

- [ ] Email notifications
- [ ] Payment gateway integration (Stripe/PayPal)
- [ ] Product reviews and ratings
- [ ] Wishlist feature
- [ ] User profile management
- [ ] Admin dashboard
- [ ] Advanced search filters
- [ ] Product recommendations
- [ ] Inventory management
- [ ] Analytics and reporting

## License

This project is licensed under the MIT License - see LICENSE file for details.

## Support

For issues and questions:
1. Check the troubleshooting section
2. Review API documentation
3. Check application logs
4. Create an issue on GitHub

## Contributors

- Your Name - Initial implementation

## Changelog

### Version 1.0.0 (2026-05-05)
- Initial release
- Complete authentication system
- Product management
- Shopping cart functionality
- Order placement and tracking
- Responsive UI
- Docker support

