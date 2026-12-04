val springGrpcVersion = providers.gradleProperty("springGrpcVersion").get()

dependencies {
    "implementation"(project(":common-core"))
    "implementation"("org.springframework.boot:spring-boot-autoconfigure")
    "api"("org.springframework.grpc:spring-grpc-core:$springGrpcVersion")
}
