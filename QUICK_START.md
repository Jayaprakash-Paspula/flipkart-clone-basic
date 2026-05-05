# Quick Start Guide

## ⚡ Fast Setup (5 minutes)

### Step 1: Run Locally with H2
```bash
# Clone and build
git clone <repo-url>
cd flipkart-clone
mvn clean install

# Run
mvn spring-boot:run

# Access
# Frontend: http://localhost:8080
# H2 Console: http://localhost:8080/h2-console
```

### Step 2: Login with Sample Credentials
**Admin:**
- Email: admin@flipkart.com
- Password: admin123

**User:**
- Email: user@flipkart.com
- Password: user123

### Step 3: Try Features
1. Browse products at http://localhost:8080
2. Add products to cart
3. Place an order
4. View order history

---

## 🐳 Docker Setup (2 minutes)

```bash
# Build and run with MySQL
docker-compose up -d

# Wait for services to start (30 seconds)
# Access: http://localhost:8080
```

---

## 📱 API Testing

### Import Postman Collection
1. Open Postman
2. Click "Import"
3. Select `Flipkart_Clone_API.postman_collection.json`
4. Replace `{{token}}` with your JWT token after login

### Or Use cURL

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@flipkart.com","password":"user123"}'
```

**Get Products:**
```bash
curl http://localhost:8080/api/products?page=0&size=12
```

**Add to Cart (with token):**
```bash
curl -X POST http://localhost:8080/api/cart/add/1?quantity=1 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## 📝 Key Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login user |
| GET | `/api/products` | Get products |
| GET | `/api/products/{id}` | Get product details |
| GET | `/api/categories` | Get categories |
| POST | `/api/cart/add/{id}` | Add to cart |
| GET | `/api/cart` | Get cart |
| POST | `/api/orders` | Place order |
| GET | `/api/orders` | Get user orders |

---

## 🛠 Troubleshooting

### Port 8080 in use?
```bash
# macOS/Linux
lsof -ti:8080 | xargs kill -9

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### MySQL connection failed?
```bash
# Check MySQL is running
mysql -u root -p

# Run with H2 instead
mvn spring-boot:run -Dspring-boot.run.arguments=""
```

### Docker not working?
```bash
# Clean everything
docker-compose down -v

# Rebuild
docker-compose up -d --build

# Check logs
docker-compose logs -f app
```

---

## 📊 Database Locations

**Development (H2):**
- URL: http://localhost:8080/h2-console
- JDBC: `jdbc:h2:mem:flipkartdb`
- User: `sa`
- Password: (empty)

**Production (MySQL):**
- Host: localhost:3306
- Database: flipkartdb
- User: flipkart
- Password: flipkart

---

## 🚀 Features Ready to Use

✅ User Authentication (JWT)  
✅ Product Search & Filter  
✅ Shopping Cart  
✅ Order Management  
✅ Admin Features  
✅ Responsive UI  
✅ API Documentation  
✅ Docker Support  
✅ Sample Data  
✅ Global Exception Handling  

---

## 📚 Next Steps

1. **Customize**: Modify sample data in `DataLoader.java`
2. **Style**: Update CSS in `src/main/resources/static/css/style.css`
3. **Extend**: Add more features (payments, reviews, etc.)
4. **Deploy**: Use Docker for production
5. **Monitor**: Check logs in `logs/` directory

---

## 💡 Tips

- Use Postman for API testing
- H2 Console for quick database inspection
- Check logs for debugging: `tail -f console.log`
- JWT token lasts 24 hours
- All passwords hashed with BCrypt
- Sample data auto-loaded on startup

---

## 📞 Support

For detailed documentation, see `README.md`  
For API details, see `Flipkart_Clone_API.postman_collection.json`  
For code structure, check `src/main/java/com/example/flipkartclone/`

Happy coding! 🎉

