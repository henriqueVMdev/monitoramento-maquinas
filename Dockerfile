# Etapa 1: compila e gera o .jar (os testes já rodam no GitHub Actions)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -B clean package -DskipTests

# Etapa 2: imagem final só com o Java e o .jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# O Render informa a porta pela variável PORT (server.port=${PORT:8080})
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
