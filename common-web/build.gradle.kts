dependencies {
    "api"(project(":common-core"))
    "api"("org.springframework:spring-web")
    "implementation"("org.springframework:spring-tx")
    "implementation"("org.springframework.boot:spring-boot-autoconfigure")
    "compileOnly"("org.springframework.boot:spring-boot-starter-webmvc")
    "compileOnly"("org.springframework.boot:spring-boot-starter-validation")
    "compileOnly"("org.projectlombok:lombok")
    "annotationProcessor"("org.projectlombok:lombok")
    "testImplementation"("org.springframework.boot:spring-boot-starter-webmvc-test")
    "testImplementation"("org.springframework.boot:spring-boot-starter-validation")
}
