# 🏫 Esprit School of Engineering

## 📄 User Management & Security System  
This project is a Spring Boot-based backend system designed to handle advanced user management and security functionalities, including dynamic search, AI-based anomaly detection, CAPTCHA, 2FA, and role-based access control.

---

## 🚀 Features

### 👥 User Management

#### ✅ Full CRUD Operations  
Create, Read, Update, and Delete functionalities for managing User entities efficiently.

#### 🔎 Dynamic User Search  
Real-time search to find users by email, username, and other fields. Results appear instantly as the user types.

#### 📲 Enhanced User Management with SMS and Email Verification  
- SMS-based password recovery  
- Email verification for account activation

---

### 🔐 Security & Authentication

#### 🌍 Geolocation-Based Authentication with 2FA  
Triggers two-factor authentication when a login attempt is made from a new geographic location.

#### 🤖 AI-Based Anomaly Detection with 2FA Trigger  
Detects unusual login activity based on User-Agent analysis using an AI model. If an anomaly is found, 2FA is enforced.

#### 🧩 CAPTCHA Verification  
Integrates CAPTCHA validation to prevent automated or malicious login attempts.

#### 🛡️ Keycloak Integration for Role-Based Access Control  
Implements secure access control using Keycloak, ensuring users can only access resources appropriate to their role.

---

## 🛠️ Tech Stack

- **Backend Framework**: Spring Boot (Java)  
- **Database**: MySQL  
- **Security**: Spring Security, Keycloak  
- **Notifications**:  
  - SMS: For password recovery  
  - Email: For verification  
- **AI/ML**: Python microservice or integrated model for anomaly detection  
- **Additional Tools**:  
  - Google reCAPTCHA (for CAPTCHA)  
  - HTML Canvas or Signature Pad (optional extension)
