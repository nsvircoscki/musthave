# Imagem da API do MustHave, em duas etapas:
# 1. "build": usa o JDK + Maven para compilar e gerar o .jar
# 2. a imagem final só tem o Java para RODAR o .jar (fica bem menor)

FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Copia primeiro só o pom.xml e baixa as dependências.
# O Docker guarda cada etapa em cache: se só o código mudar, ele não baixa tudo de novo.
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline

COPY src src
RUN ./mvnw -q -B package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
