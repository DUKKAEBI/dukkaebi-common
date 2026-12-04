dependencies {
    "api"(project(":dukkaebi-contracts"))
    "api"("org.springframework.boot:spring-boot-starter-amqp")
    "implementation"("org.springframework.boot:spring-boot-transaction")
    "implementation"("tools.jackson.core:jackson-databind")
}
