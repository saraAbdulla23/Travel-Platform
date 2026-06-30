# 🚀 Lets-Travel (Sabdulla)

## 📌 Overview

This project is an advanced **Travel Management System** built using a **Spring Boot microservices architecture**, designed to provide a scalable, secure, and role-based travel booking experience.

It extends a core travel platform with **personalization, recommendations, payments, analytics, and reporting**, while ensuring strong security, CI/CD automation, and a responsive frontend.

The system supports three main roles:

* **Admin**
* **Travel Manager**
* **Traveler**

Each role has dedicated permissions and features tailored to its responsibilities.

---

## 🧩 Architecture

The system is composed of multiple microservices:

* **API Gateway**
* **Eureka Discovery Service**
* **User Service**
* **Travel Service**
* **Booking Service**
* **Payment Service**
* **Feedback Service**
* **Recommendation Service**
* **Report Service**
* **Frontend (Angular + Nginx)**

### Databases & Infrastructure

* **PostgreSQL** → relational data (users, bookings, payments, etc.)
* **Neo4j** → recommendation engine (graph-based personalization)
* **Elasticsearch (planned/optional)** → search & autocomplete

---

## 👥 Role-Based Features

### 🔴 Admin

* View system-wide analytics (income, travels, managers performance)
* Rank travel managers based on performance metrics
* Review reports from users
* Access all travel, user, and feedback data for oversight

---

### 🟡 Travel Manager

* Create and manage travel offers
* View income, bookings, and traveler statistics
* Manage subscribers per travel
* Analyze feedback and improve services
* Access traveler experience features for optimization

---

### 🟢 Traveler

* Search travels with autocomplete (Elasticsearch-based)
* Receive personalized recommendations (Neo4j-based)
* Subscribe/unsubscribe to travels (with cutoff rules)
* Make secure payments (Stripe integration)
* Submit feedback after trips
* Report users or managers
* View personal travel history and statistics

---

## 🔍 Core Features

* 🔐 Role-Based Access Control (RBAC)
* 🔎 Smart search + autocomplete
* 🤖 Recommendation engine (Neo4j graph-based)
* 💳 Secure payment processing (Stripe)
* 🧾 Feedback & reporting system
* 📊 Analytics dashboards per role
* 📱 Fully responsive UI (Angular frontend)
* ⚡ API Gateway routing with Spring Cloud

---

## 🧪 Testing & Quality Assurance

* Unit tests (JUnit)
* Integration tests across services
* End-to-end system testing
* SonarQube static code analysis
* Automated CI/CD pipeline via Jenkins
* Regression testing after updates

---

## 🔐 Security & Compliance

* JWT-based authentication & authorization
* Role-based access control enforcement
* Secure API Gateway routing
* SSL/TLS-ready communication layer
* Secure payment processing via Stripe
* Data protection aligned with modern security practices (GDPR-ready approach)
* Protection of sensitive data (tokens, credentials, payment info)

---

## ⚙️ CI/CD Pipeline (Jenkins)

The project uses a fully automated pipeline:

* Backend build & test (parallelized)
* SonarQube analysis
* Quality Gate enforcement
* Frontend build & test
* Docker image creation for all services
* Automated deployment (Docker-based)
* Health checks & service validation
* Email notifications for build status

---

## 🐳 Deployment

* Dockerized microservices
* Docker Compose orchestration
* Multi-service network communication (`ecommerce-net`)
* Centralized service discovery via Eureka

---

## 🎯 Key Learning Outcomes

* Microservices architecture design
* Role-based system engineering
* Graph-based recommendation systems (Neo4j)
* Secure payment integration
* Full CI/CD pipeline implementation
* Scalable backend system design
* Real-world DevOps practices with Jenkins + Docker