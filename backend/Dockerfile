# Étape 1 : fabriquer le .jar
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# D'abord les dépendances : Docker les garde en cache tant que le pom ne change pas
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -B dependency:go-offline

# Ensuite le code
COPY src src
RUN ./mvnw -B package -DskipTests

# Étape 2 : l'image finale, avec seulement le .jar
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]