# Multi-stage Docker build for CareerCompass
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY . .
RUN javac -cp ".;lib/*;lib/mysql-connector-j-8.3.0.jar" -d bin $(find src/main/java -name "*.java")

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/bin ./bin
COPY --from=build /app/lib ./lib
COPY --from=build /app/src/main/resources/web ./src/main/resources/web
COPY --from=build /app/src/main/resources/db.properties ./src/main/resources/db.properties
COPY schema.sql ./

EXPOSE 8080
ENV PORT=8080
CMD ["java", "-cp", "bin:lib/*:lib/mysql-connector-j-8.3.0.jar", "com.careercompass.Main"]
