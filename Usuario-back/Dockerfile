# Imagen para desplegar Usuario-back en Render (Render no tiene Java nativo: usa este Dockerfile).
FROM maven:3.9-eclipse-temurin-17 AS compilar
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=compilar /app/target/*.jar app.jar
# Memoria ajustada al plan gratuito de Render (512 MB).
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"
EXPOSE 8081
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
