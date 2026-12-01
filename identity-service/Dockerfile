# syntax=docker/dockerfile:1

# ---------- Estágio de build: Maven + JDK 21 ----------
# Mesma versão do Maven Wrapper do projeto.
FROM maven:3.9.16-eclipse-temurin-21-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
# O cache do repositório Maven é reaproveitado entre builds e não entra na imagem.
# Os testes rodam no "mvn verify", não no build da imagem.
RUN --mount=type=cache,target=/root/.m2 mvn -B package -DskipTests
# Separa o JAR em camadas: as dependências mudam pouco; o código, sempre.
RUN cp target/*.jar app.jar \
 && java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

# ---------- Estágio de execução: somente o JRE 21 ----------
FROM eclipse-temurin:21.0.13_9-jre-alpine
RUN addgroup -S spring && adduser -S spring -G spring
WORKDIR /app
# Da camada que menos muda para a que mais muda, para aproveitar o cache do Docker.
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./
USER spring
EXPOSE 8080
# O Java 21 respeita o limite de memória do container; aqui só se define a fatia do heap.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
# Credenciais e URL do banco chegam por variáveis de ambiente na execução.
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
