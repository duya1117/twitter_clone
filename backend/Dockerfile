# Java 17 기반 이미지 사용
FROM openjdk:17-jdk-slim

# 작업 디렉토리 설정
WORKDIR /app

# Gradle wrapper 및 소스 복사
COPY . .

# Gradle 빌드 (테스트 생략)
RUN ./gradlew clean build -x test

# 포트 오픈
EXPOSE 8080

# 애플리케이션 실행
CMD ["java", "-jar", "build/libs/backend-0.0.1-SNAPSHOT.jar"]
