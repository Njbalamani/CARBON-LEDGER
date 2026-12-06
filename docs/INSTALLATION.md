# Installation Guide

## Prerequisites
- Java 21+
- Maven 3.9+
- Node.js 20+ / npm
- PostgreSQL 15+ (production) or use built-in H2 dev profile
- Redis (optional; only when `CACHE_PROVIDER=redis`)

## 1) Backend (dev, H2)
```powershell
cd D:\CarbonLedger\backend
mvn spring-boot:run
```
- API: http://localhost:8080
- Swagger: http://localhost:8080/api/docs
- H2 console (dev): http://localhost:8080/h2-console (JDBC: `jdbc:h2:file:./data/carbonledger`)

## 2) Frontend
```powershell
cd D:\CarbonLedger\frontend
npm install
npm run dev
```
- UI: http://localhost:5173 (proxies `/api` to backend)

## 3) Production profile (PostgreSQL)
Set env vars (see `.env.example`) and run:
```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
$env:DB_URL="jdbc:postgresql://localhost:5432/carbonledger"
$env:DB_USERNAME="carbonledger"
$env:DB_PASSWORD="..."
$env:JWT_SECRET="...long random..."
$env:ENCRYPTION_KEY="...32-byte key..."
$env:DEMO_DATA="false"
mvn -f D:\CarbonLedger\backend\pom.xml spring-boot:run
```

## 4) Demo login (dev seed only)
- manager@carbonledger.local / ChangeMe@123
- analyst@carbonledger.local / ChangeMe@123
- auditor@carbonledger.local / ChangeMe@123

Demo data and sample emission factors are for local development only. Replace sample factors with verified official sources before reporting.
