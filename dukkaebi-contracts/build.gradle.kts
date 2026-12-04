import com.google.protobuf.gradle.id

plugins {
    id("com.google.protobuf") version "0.10.1"
}

val protobufVersion = providers.gradleProperty("protobufVersion").get()
val grpcJavaVersion = providers.gradleProperty("grpcJavaVersion").get()

dependencies {
    api("com.google.protobuf:protobuf-java:$protobufVersion")
    api("io.grpc:grpc-protobuf:$grpcJavaVersion")
    api("io.grpc:grpc-stub:$grpcJavaVersion")
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:$protobufVersion"
    }
    plugins {
        id("grpc") {
            artifact = "io.grpc:protoc-gen-grpc-java:$grpcJavaVersion"
        }
    }
    generateProtoTasks {
        ofSourceSet("main").configureEach {
            plugins {
                id("grpc") {
                    option("@generated=omit")
                }
            }
        }
    }
}
