# API Documentation - Flipkart Clone

## Table of Contents
- [Authentication](#authentication)
- [Products](#products)
- [Categories](#categories)
- [Cart](#cart)
- [Orders](#orders)
- [Error Handling](#error-handling)
- [Status Codes](#status-codes)

---

## Base URL
```
http://localhost:8080/api
```

## Authentication
All authenticated endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

---

## Authentication

### POST /auth/register
Create a new user account.

**Request:**
```json
POST /auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "securePassword123",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "1234567890"
}
```

**Response:** `201 Created`
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "userId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}
```

**Errors:**
- `400 Bad Request` - Email already exists
- `400 Bad Request` - Validation failed

---

### POST /auth/login
Authenticate user and get JWT token.

**Request:**
```json
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "securePassword123"
}
```

**Response:** `200 OK`
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "userId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}
```

**Errors:**
- `401 Unauthorized` - Invalid credentials

---

## Products

### GET /products
Get paginated list of all active products.

**Parameters:**
- `page` (query): Page number (default: 0)
- `size` (query): Page size (default: 12, max: 100)

**Request:**
```
GET /products?page=0&size=12
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "name": "Dell Inspiron 15 Laptop",
      "sku": "DELL-INS-15",
      "description": "Intel Core i5 Laptop with 8GB RAM",
      "price": 899.99,
      "discount": 99.99,
      "stockQuantity": 50,
      "imageUrl": "https://...",
      "rating": 4.5,
      "reviewCount": 125,
      "categoryId": 1,
      "categoryName": "Electronics",
      "active": true
    }
  ],
  "totalPages": 2,
  "totalElements": 15,
  "number": 0,
  "size": 12,
  "hasPrevious": false,
  "hasNext": true
}
```

---

### GET /products/{id}
Get detailed information about a specific product.

**Request:**
```
GET /products/1
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "Dell Inspiron 15 Laptop",
  "sku": "DELL-INS-15",
  "description": "Intel Core i5 Laptop with 8GB RAM and SSD",
  "price": 899.99,
  "discount": 99.99,
  "stockQuantity": 50,
  "imageUrl": "https://via.placeholder.com/300",
  "rating": 4.5,
  "reviewCount": 125,
  "categoryId": 1,
  "categoryName": "Electronics",
  "active": true
}
```

**Errors:**
- `404 Not Found` - Product not found
- `404 Not Found` - Product not available

---

### GET /products/category/{categoryId}
Get products filtered by category.

**Parameters:**
- `categoryId` (path): Category ID
- `page` (query): Page number (default: 0)
- `size` (query): Page size (default: 12)

**Request:**
```
GET /products/category/1?page=0&size=12
```

**Response:** `200 OK` (Same structure as /products)

**Errors:**
- `404 Not Found` - Category not found

---

### GET /products/search
Search products by name or description.

**Parameters:**
- `query` (query, required): Search term
- `categoryId` (query, optional): Filter by category
- `page` (query): Page number (default: 0)
- `size` (query): Page size (default: 12)

**Request:**
```
GET /products/search?query=laptop
GET /products/search?query=shirt&categoryId=2&page=0&size=12
```

**Response:** `200 OK` (Same structure as /products)

---

### POST /products
Create a new product (Admin only).

**Authentication:** Required (ROLE_ADMIN)

**Request:**
```json
POST /products
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "name": "New Product",
  "sku": "NEW-PROD-001",
  "description": "Product description",
  "price": 99.99,
  "discount": 10.00,
  "stockQuantity": 100,
  "categoryId": 1,
  "imageUrl": "https://..."
}
```

**Response:** `201 Created`
```json
{
  "id": 8,
  "name": "New Product",
  "sku": "NEW-PROD-001",
  ...
}
```

**Errors:**
- `403 Forbidden` - Admin role required
- `400 Bad Request` - SKU already exists
- `404 Not Found` - Category not found

---

### PUT /products/{id}
Update an existing product (Admin only).

**Authentication:** Required (ROLE_ADMIN)

**Request:**
```json
PUT /products/1
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "name": "Updated Product",
  "description": "Updated description",
  "price": 79.99,
  "discount": 5.00,
  "stockQuantity": 150
}
```

**Response:** `200 OK`

**Errors:**
- `403 Forbidden` - Admin role required
- `404 Not Found` - Product not found

---

### DELETE /products/{id}
Delete (deactivate) a product (Admin only).

**Authentication:** Required (ROLE_ADMIN)

**Request:**
```
DELETE /products/1
Authorization: Bearer <admin_token>
```

**Response:** `204 No Content`

**Errors:**
- `403 Forbidden` - Admin role required
- `404 Not Found` - Product not found

---

## Categories

### GET /categories
Get all active categories.

**Request:**
```
GET /categories
```

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "name": "Electronics",
    "slug": "electronics",
    "description": "Electronic devices and gadgets",
    "imageUrl": "https://...",
    "active": true
  },
  {
    "id": 2,
    "name": "Fashion",
    "slug": "fashion",
    "description": "Clothing and apparel",
    "imageUrl": "https://...",
    "active": true
  }
]
```

---

### GET /categories/{id}
Get a specific category.

**Request:**
```
GET /categories/1
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "Electronics",
  "slug": "electronics",
  "description": "Electronic devices and gadgets",
  "imageUrl": "https://...",
  "active": true
}
```

**Errors:**
- `404 Not Found` - Category not found

---

### POST /categories
Create a new category (Admin only).

**Authentication:** Required (ROLE_ADMIN)

**Request:**
```json
POST /categories
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "name": "Sports",
  "slug": "sports",
  "description": "Sports equipment and gear",
  "imageUrl": "https://..."
}
```

**Response:** `201 Created`

---

## Cart

### GET /cart
Get current user's shopping cart.

**Authentication:** Required (ROLE_USER)

**Request:**
```
GET /cart
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "userId": 1,
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Dell Inspiron 15 Laptop",
      "productImage": "https://...",
      "productPrice": 800.00,
      "quantity": 1,
      "subtotal": 800.00
    }
  ],
  "totalPrice": 800.00,
  "totalItems": 1
}
```

**Errors:**
- `401 Unauthorized` - Not authenticated

---

### POST /cart/add/{productId}
Add a product to cart or increase quantity if already exists.

**Authentication:** Required (ROLE_USER)

**Parameters:**
- `productId` (path): Product ID
- `quantity` (query, optional): Quantity (default: 1)

**Request:**
```
POST /cart/add/1?quantity=2
Authorization: Bearer <token>
```

**Response:** `200 OK` (Returns updated cart)

**Errors:**
- `401 Unauthorized` - Not authenticated
- `404 Not Found` - Product not found
- `400 Bad Request` - Insufficient stock
- `400 Bad Request` - Invalid quantity

---

### PUT /cart/update/{cartItemId}
Update quantity of an item in cart.

**Authentication:** Required (ROLE_USER)

**Parameters:**
- `cartItemId` (path): Cart item ID
- `quantity` (query): New quantity

**Request:**
```
PUT /cart/update/1?quantity=3
Authorization: Bearer <token>
```

**Response:** `200 OK` (Returns updated cart)

**Errors:**
- `400 Bad Request` - Invalid quantity
- `400 Bad Request` - Insufficient stock

---

### DELETE /cart/remove/{cartItemId}
Remove an item from cart.

**Authentication:** Required (ROLE_USER)

**Request:**
```
DELETE /cart/remove/1
Authorization: Bearer <token>
```

**Response:** `200 OK` (Returns updated cart)

---

### DELETE /cart/clear
Clear entire cart.

**Authentication:** Required (ROLE_USER)

**Request:**
```
DELETE /cart/clear
Authorization: Bearer <token>
```

**Response:** `204 No Content`

---

## Orders

### POST /orders
Place a new order from current cart.

**Authentication:** Required (ROLE_USER)

**Request:**
```json
POST /orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "shippingAddress": "123 Main Street",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "orderNumber": "ORD-1234567890-ABCD1234",
  "totalAmount": 800.00,
  "status": "PENDING",
  "shippingAddress": "123 Main Street",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "createdAt": "2026-05-05T10:30:00",
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Dell Inspiron 15 Laptop",
      "quantity": 1,
      "price": 800.00,
      "subtotal": 800.00
    }
  ]
}
```

**Errors:**
- `400 Bad Request` - Cart is empty
- `400 Bad Request` - Validation failed

---

### GET /orders
Get user's orders (paginated).

**Authentication:** Required (ROLE_USER)

**Parameters:**
- `page` (query): Page number (default: 0)
- `size` (query): Page size (default: 10)

**Request:**
```
GET /orders?page=0&size=10
Authorization: Bearer <token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "orderNumber": "ORD-1234567890-ABCD1234",
      "totalAmount": 800.00,
      "status": "PENDING",
      ...
    }
  ],
  "totalPages": 1,
  "totalElements": 1,
  "number": 0,
  "size": 10
}
```

---

### GET /orders/{id}
Get order details.

**Authentication:** Required (ROLE_USER)

**Request:**
```
GET /orders/1
Authorization: Bearer <token>
```

**Response:** `200 OK` (Order details)

**Errors:**
- `404 Not Found` - Order not found

---

### GET /orders/number/{orderNumber}
Get order by order number.

**Authentication:** Required (ROLE_USER)

**Request:**
```
GET /orders/number/ORD-1234567890-ABCD1234
Authorization: Bearer <token>
```

**Response:** `200 OK` (Order details)

---

### PUT /orders/{id}/cancel
Cancel an order (only if status is PENDING or CONFIRMED).

**Authentication:** Required (ROLE_USER)

**Request:**
```
PUT /orders/1/cancel
Authorization: Bearer <token>
```

**Response:** `204 No Content`

**Errors:**
- `400 Bad Request` - Cannot cancel delivered/cancelled orders
- `404 Not Found` - Order not found

---

### PUT /orders/{id}/status
Update order status (Admin only).

**Authentication:** Required (ROLE_ADMIN)

**Parameters:**
- `status` (query): New status (PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)

**Request:**
```
PUT /orders/1/status?status=SHIPPED
Authorization: Bearer <admin_token>
```

**Response:** `200 OK` (Updated order)

**Errors:**
- `403 Forbidden` - Admin role required
- `400 Bad Request` - Invalid status

---

## Error Handling

All errors follow this format:

```json
{
  "status": 400,
  "message": "Error description",
  "timestamp": "2026-05-05T10:30:00",
  "path": "/api/endpoint",
  "error": "BAD_REQUEST"
}
```

---

## Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Internal Server Error |

---

## Order Statuses

- `PENDING` - Order just placed
- `CONFIRMED` - Order confirmed by admin
- `SHIPPED` - Order is in transit
- `DELIVERED` - Order delivered to customer
- `CANCELLED` - Order cancelled

---

## Tips & Best Practices

1. **Store Token:** Save JWT token after login for subsequent requests
2. **Error Handling:** Always check response status codes
3. **Pagination:** Use page and size parameters for list endpoints
4. **Search:** Use search endpoint for product discovery
5. **Cart Management:** Cart is per-user, automatically created on registration
6. **Order Placement:** Ensure cart has items before placing order

---

## Example Workflow

```bash
# 1. Register/Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@flipkart.com","password":"user123"}' \
  > response.json

# Extract token from response.json

# 2. Get Products
curl http://localhost:8080/api/products?page=0&size=12

# 3. Add to Cart
curl -X POST http://localhost:8080/api/cart/add/1?quantity=1 \
  -H "Authorization: Bearer YOUR_TOKEN"

# 4. Get Cart
curl http://localhost:8080/api/cart \
  -H "Authorization: Bearer YOUR_TOKEN"

# 5. Place Order
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "shippingAddress": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001"
  }'

# 6. Get Orders
curl http://localhost:8080/api/orders?page=0&size=10 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

---

For more information, see [README.md](./README.md)

