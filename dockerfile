FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

# Copiar el archivo .jar de la aplicación
COPY target/*.jar app.jar

# Copiar el Wallet de Oracle directamente dentro de la imagen
COPY src/wallet /app/wallet

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]