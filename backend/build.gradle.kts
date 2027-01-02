plugins {
	java
	id("org.springframework.boot") version "4.2.0"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.whatisyagu"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.apache.commons:commons-csv:1.14.0")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	// 응원팀 알맹이(content/quiz/quiz.yaml)를 읽는다. 버전은 Spring Boot가 정한다 (D-136)
	implementation("org.yaml:snakeyaml")
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("org.springframework.boot:spring-boot-testcontainers")
	testImplementation("org.testcontainers:testcontainers-junit-jupiter")
	testImplementation("org.testcontainers:testcontainers-postgresql")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}

// 응원팀 쏠림 검사 (F2 명세 6.4, D-137). tools/quiz-balance.py 가 부른다
tasks.register<JavaExec>("quizBalance") {
	classpath = sourceSets["test"].runtimeClasspath
	mainClass = "com.whatisyagu.quiz.QuizBalance"
	args(
		providers.gradleProperty("quizContent").getOrElse("../content"),
		providers.gradleProperty("quizReport").getOrElse("build/quiz-balance.md"),
	)
}
