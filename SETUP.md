# Setup

Requires Java 21, Docker, Spring Boot 4.2.x and Spring AI 2.1.

## Maven (pom.xml)

```xml
<properties>
    <spring-ai.version>2.1.1</spring-ai.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>${spring-ai.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-openai</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-vector-store-qdrant</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-markdown-document-reader</artifactId>
    </dependency>
</dependencies>
```

## Gradle (build.gradle)

```groovy
dependencies {
    implementation platform('org.springframework.ai:spring-ai-bom:2.1.1')
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-qdrant'
    implementation 'org.springframework.ai:spring-ai-markdown-document-reader'
}
```

## Run

```bash
export OPENAI_API_KEY=your-key
docker compose up -d
```

Ingestion as a one-off job:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=ingest
./gradlew bootRun --args='--spring.profiles.active=ingest'
```

Ingestion through the API, with the application running:

```bash
curl -X POST http://localhost:8090/api/admin/ingestion
```

Qdrant dashboard: http://localhost:6333/dashboard
