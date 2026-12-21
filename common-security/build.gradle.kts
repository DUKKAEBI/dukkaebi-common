dependencies {
    "api"(project(":common-core"))
    "api"("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    "implementation"("org.springframework.boot:spring-boot-autoconfigure")
    "compileOnly"("org.springframework.boot:spring-boot-starter-webmvc")
    "compileOnly"("org.springframework:spring-webflux")
    "compileOnly"("org.springframework.data:spring-data-redis")
    "compileOnly"("org.projectlombok:lombok")
    "annotationProcessor"("org.projectlombok:lombok")
    "testImplementation"("org.springframework.boot:spring-boot-starter-webmvc")
    "testImplementation"("org.springframework.boot:spring-boot-starter-webflux")
}
