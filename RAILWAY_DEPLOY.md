# Pizza Delivery Backend - Railway Deployment Guide

Backend API untuk aplikasi Pizza Delivery yang siap di-deploy ke Railway.

## 🚀 Deployment ke Railway

### Prerequisites

- Akun Railway (https://railway.app)
- Database MySQL (bisa provision dari Railway)

### Environment Variables yang Diperlukan

Set environment variables berikut di Railway Dashboard:

```env
# Database Configuration
DB_URL=jdbc:mysql://[host]:[port]/[database_name]?useSSL=true&serverTimezone=UTC
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password

# JWT Configuration
JWT_SECRET=your-secret-key-minimum-256-bits-for-hs256
JWT_EXPIRATION=86400000

# Port (Railway akan set otomatis)
PORT=8080
```

### Langkah-langkah Deploy

1. **Push Code ke GitHub**

   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin <your-repo-url>
   git push -u origin main
   ```

2. **Create New Project di Railway**

   - Login ke Railway Dashboard
   - Klik "New Project"
   - Pilih "Deploy from GitHub repo"
   - Select repository ini

3. **Provision MySQL Database**

   - Di Railway project, klik "New"
   - Pilih "Database" → "Add MySQL"
   - Railway akan auto-generate database credentials
   - Copy connection details ke environment variables

4. **Configure Environment Variables**

   - Buka project settings
   - Navigate ke "Variables" tab
   - Add semua environment variables yang diperlukan
   - Railway akan auto-detect Dockerfile dan deploy

5. **Deploy!**
   - Railway akan otomatis build dan deploy
   - Monitor logs untuk memastikan deployment berhasil
   - Dapatkan public URL dari settings

### 📝 Catatan Penting

- **Memory Limit**: Aplikasi dikonfigurasi dengan `-Xmx256m` untuk hemat memory
- **CORS**: Sudah dikonfigurasi untuk accept all origins (sesuaikan untuk production)
- **Health Check**: Endpoint `/health` tersedia untuk monitoring
- **Database**: Hibernate DDL auto-update aktif (hati-hati di production!)

### 🔧 Build Lokal

Untuk test build lokal:

```bash
# Clean dan build
./mvnw clean package -DskipTests

# Run dengan environment variables
set DB_URL=jdbc:mysql://localhost:3306/pizzadelivery
set DB_USERNAME=root
set DB_PASSWORD=password
set JWT_SECRET=your-secret-key-here
set JWT_EXPIRATION=86400000
java -jar target/pizzadelivery.jar
```

### 🐳 Docker Build Lokal

```bash
# Build image
docker build -t pizzadelivery-backend .

# Run container
docker run -p 8080:8080 \
  -e DB_URL=jdbc:mysql://host.docker.internal:3306/pizzadelivery \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=password \
  -e JWT_SECRET=your-secret-key \
  -e JWT_EXPIRATION=86400000 \
  pizzadelivery-backend
```

## 🔍 Testing

Setelah deploy, test API dengan:

```bash
# Health check
curl https://your-app.railway.app/health

# Register user
curl -X POST https://your-app.railway.app/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"nama":"Test User","email":"test@example.com","password":"password123","noHp":"08123456789"}'
```

## 📚 API Documentation

- Base URL: `https://your-app.railway.app`
- Health Check: `GET /health`
- Auth Endpoints: `/api/auth/**`
- Public Endpoints: Lihat `SecurityConfig.java`

## ⚠️ Troubleshooting

### Build Failed

- Pastikan Java 21 tersedia
- Check Railway build logs
- Verify `pom.xml` tidak ada error

### Connection Timeout

- Verify database credentials
- Check MySQL service status di Railway
- Ensure `DB_URL` format benar

### Out of Memory

- Increase memory limit di Railway settings
- Adjust `-Xmx` parameter di Dockerfile

## 🛠️ Tech Stack

- Java 21
- Spring Boot 3.2.0
- MySQL
- JWT Authentication
- Lombok
- Maven

## 📞 Support

Jika ada masalah, check:

1. Railway logs
2. Database connection
3. Environment variables
4. GitHub repository sync
