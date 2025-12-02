# --- TAHAP 1: BUILD (Masak Kodenya) ---
FROM maven:3.9.9-eclipse-temurin-23 AS build
WORKDIR /app

# Copy pom.xml dulu untuk cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Baru copy source code
COPY src ./src

# Build project dan skip testing biar cepet
RUN mvn clean package -DskipTests -B -q

# --- TAHAP 2: RUN (Sajikan yang Mateng Aja) ---
# Pakai Java versi "Alpine" (Versi super ringan, cuma 100MB-an)
FROM eclipse-temurin:23-jre-alpine
WORKDIR /app

# Copy hasil masakan dari Tahap 1
COPY --from=build /app/target/pizzadelivery.jar app.jar

# Expose port untuk Railway
EXPOSE 8080

# Setting Port (Biar nurut sama Railway)
ENV SERVER_PORT=${PORT:-8080}

# Perintah menjalankan aplikasi dengan diet memori ketat
# -Xmx256m: Maksimal makan RAM cuma 256MB (Aman buat Railway)
ENTRYPOINT ["java", "-Xmx512m", "-Xms256m", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]