# 🌐 Internify – Backend System

## 🏫 Esprit School of Engineering

## 📄 Overview

**Internify** is a professional internship and networking platform inspired by LinkedIn, developed to connect students, companies, and institutions. The backend system is built with **Spring Boot** and **MySQL**, providing core services such as user authentication, offer and application handling, reclamation management, contract/report processing, and real-time communication.

This document outlines the backend architecture, modules, and technologies powering Internify.

---

## 🧩 System Modules

Internify's backend is modular and organized into the following components:

### 1. 👤 User Management
- Manages user registration, login, roles (student, company, admin), and verification mechanisms.

### 2. 📄 Contract & Report Management
- Handles internship contracts and end-of-internship reports, including status tracking and digital signatures.

### 3. 📤 Internship Demands & Company Responses
- Students can post internship demands and receive responses from companies. Enables dynamic interaction and filtering.

### 4. 📬 Reclamation System
- Allows users to submit complaints and receive admin responses. Tracks status and notifies users on updates.

### 5. 💼 Offer & Application Management
- Companies can publish offers. Students can browse and apply, with application tracking included.

### 6. 💬 Conversation & Chat
- Enables messaging between users and companies for real-time or asynchronous communication.

---

## ✅ Functional Requirements

- Full CRUD operations for all major entities (users, offers, demands, etc.)
- Authentication and authorization (JWT or OAuth2)
- Role-based access (user, company, admin)
- Email and SMS notifications
- Status tracking (contracts, reports, reclamations, applications)
- File upload/download for reports and contracts
- Realtime-like chat functionality (WebSocket-ready APIs)

---

## 🔒 Non-Functional Requirements

- Secure authentication and authorization
- Modular and scalable RESTful architecture
- Clean separation between layers (Controller, Service, Repository)
- Error handling and validation
- Notifications via email and/or SMS
- PDF generation (for signed reports/contracts)
- Easily integrable with frontend (Angular, React, etc.)

---

## 🛠️ Technologies Used

| Layer         | Tools / Frameworks                         |
|---------------|--------------------------------------------|
| **Backend**   | Spring Boot, Spring Data JPA, Spring MVC   |
| **Security**  | Spring Security, JWT, (optional Keycloak)  |
| **Database**  | MySQL                                      |
| **ORM**       | Hibernate (via Spring Data JPA)            |
| **PDF Tools** | Apache PDFBox or iText (for reports)       |
| **Notifications** | JavaMailSender (Email), Twilio or other (SMS) |
| **API Design**| RESTful APIs with layered architecture     |
| **Testing**   | postman                            |



