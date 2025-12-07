# 🚕 RideShare Backend – Spring Boot + MongoDB + JWT

A mini ride-sharing backend built for learning **Spring Boot**, **MongoDB**, **JWT Authentication**, **Validation**, and **Role-based Authorization**.

---

# 📌 **Features**

This project implements:

* User Registration (User / Driver)
* Login with JWT Token
* Password encryption using BCrypt
* Create Ride (USER only)
* View Pending Rides (DRIVER only)
* Accept Ride (DRIVER only)
* Complete Ride (USER or DRIVER)
* View User's Ride History
* Input Validation (Jakarta Validation)
* Global Exception Handling
* Clean folder structure (Controller → Service → Repository)

---

# 🛠️ **Tech Stack**

* **Spring Boot 3**
* **Java 17**
* **MongoDB**
* **Spring Security**
* **JWT (JJWT 0.11.5)**
* **BCrypt Password Encoder**
* **Postman** for testing

---

# 📂 **Project Folder Structure**

```
src/main/java/org/example/rideshare/
 ├── config/
 │     ├── SecurityConfig.java
 │     └── JwtAuthenticationFilter.java
 ├── controller/
 │     ├── AuthController.java
 │     ├── RideController.java
 │     └── DriverController.java
 ├── dto/
 │     ├── RegisterRequest.java
 │     ├── LoginRequest.java
 │     ├── CreateRideRequest.java
 │     ├── AuthResponse.java
 ├── exception/
 │     ├── GlobalExceptionHandler.java
 │     ├── NotFoundException.java
 │     └── BadRequestException.java
 ├── model/
 │     ├── User.java
 │     └── Ride.java
 ├── repository/
 │     ├── UserRepository.java
 │     └── RideRepository.java
 ├── service/
 │     ├── AuthService.java
 │     └── RideService.java
 └── util/
       └── JwtUtil.java
```

---

# ⚙️ **Setup Instructions**

## **1️⃣ Install Dependencies**

You need:

* Java 17+
* Maven
* MongoDB running locally at:

  ```
  mongodb://localhost:27017
  ```

## **2️⃣ Clone Repository**

```bash
git clone https://github.com/<your-username>/rideshare.git
cd rideshare
```

## **3️⃣ Configure Application Properties**

In `src/main/resources/application.properties`:

```properties
server.port=8081

spring.data.mongodb.uri=mongodb://localhost:27017/rideshare

app.jwt.secret=ReplaceThisWithA32CharSecretKey123456
app.jwt.expiration-ms=86400000
```

⚠️ Your JWT secret must be **at least 32 characters**.

## **4️⃣ Run the Application**

```bash
mvn spring-boot:run
```

Server runs on:

```
http://localhost:8081
```

---

# 🔐 **Authentication Flow**

1. Register (User or Driver)
2. Login → Receive JWT Token
3. All protected endpoints require:

```
Authorization: Bearer <token>
```

---

# 🚀 **API Endpoints**

---

# 🧑‍🤝‍🧑 AUTH ROUTES

---

## **1️⃣ Register User / Driver**

### **POST** `/api/auth/register`

### Request Body

```json
{
  "username": "john",
  "password": "1234",
  "role": "ROLE_USER"
}
```

### Example Response

```json
{
  "token": "<jwt_token>",
  "username": "john",
  "role": "ROLE_USER"
}
```

---

## **2️⃣ Login**

### **POST** `/api/auth/login`

### Request Body

```json
{
  "username": "john",
  "password": "1234"
}
```

### Response

```json
{
  "token": "<jwt_token>",
  "username": "john",
  "role": "ROLE_USER"
}
```

---

# 🚕 USER ROUTES

---

## **3️⃣ Create Ride (USER)**

### **POST** `/api/v1/rides`

### Headers

```
Authorization: Bearer <user_token>
Content-Type: application/json
```

### Body

```json
{
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar"
}
```

### Response

```json
{
  "id": "67a5a218e15db87e306812fd",
  "userId": "67a59f58e15db87e306812fb",
  "driverId": null,
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar",
  "status": "REQUESTED",
  "createdAt": "2025-02-09T10:15:22.123+00:00"
}
```

---

## **4️⃣ Get My Rides (USER)**

### **GET** `/api/v1/user/rides`

### Headers

```
Authorization: Bearer <user_token>
```

### Response

```json
[
  {
    "id": "67a5a218e15db87e306812fd",
    "pickupLocation": "Koramangala",
    "dropLocation": "Indiranagar",
    "status": "REQUESTED",
    "driverId": null,
    "createdAt": "2025-02-09T10:15:22.123+00:00"
  }
]
```

---

# 🚗 DRIVER ROUTES

---

## **5️⃣ Get Pending Ride Requests (DRIVER)**

### **GET** `/api/v1/driver/rides/requests`

### Headers

```
Authorization: Bearer <driver_token>
```

### Response

```json
[
  {
    "id": "67a5a218e15db87e306812fd",
    "pickupLocation": "Koramangala",
    "dropLocation": "Indiranagar",
    "status": "REQUESTED"
  }
]
```

---

## **6️⃣ Accept a Ride (DRIVER)**

### **POST** `/api/v1/driver/rides/{rideId}/accept`

### Headers

```
Authorization: Bearer <driver_token>
```

### Example Response

```json
{
  "id": "67a5a218e15db87e306812fd",
  "status": "ACCEPTED",
  "driverId": "67a59faf123",
  "userId": "67a59f58e15db87e306812fb"
}
```

---

# 🏁 Complete Ride

---

## **7️⃣ Complete Ride (USER or DRIVER)**

### **POST** `/api/v1/rides/{rideId}/complete`

### Headers

```
Authorization: Bearer <token>
```

### Response

```json
{
  "id": "67a5a218e15db87e306812fd",
  "status": "COMPLETED",
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar"
}
```

---

# ❗ Error Response Examples

## Validation Error

```json
{
  "error": "VALIDATION_ERROR",
  "message": "Pickup is required",
  "timestamp": "2025-02-09T12:00:00Z"
}
```

## Bad Request

```json
{
  "error": "BAD_REQUEST",
  "message": "only ROLE_DRIVER can accept rides",
  "timestamp": "2025-02-09T12:00:00Z"
}
```

## Not Found

```json
{
  "error": "NOT_FOUND",
  "message": "ride not found",
  "timestamp": "2025-02-09T12:00:00Z"
}
```

---
