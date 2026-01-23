# LSP Configuration for OpenCode Integration

## Overview

When using OpenCode with LunarVim LSP for Java projects, additional configuration may be required compared to traditional IDEs (IntelliJ, Eclipse, VS Code). This document outlines the necessary setup for proper LSP functionality.

## Problem

In traditional IDEs, Java projects are automatically detected and configured. However, when using OpenCode with LunarVim:

1. **Auto-detection limitations**: LSP may not recognize Java projects without proper build configuration
2. **Dependency resolution**: Import statements and class resolution may fail
3. **Interface contract validation**: Method signature errors may not be detected

## Solution

### 1. Maven Project Structure

For OpenCode's LSP to properly detect and resolve Java dependencies, ensure your project has a `pom.xml` file with required dependencies:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.taskgo</groupId>
    <artifactId>userservice</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <properties>
        <java.version>21</java.version>
        <spring-cloud.version>2023.0.0</spring-cloud.version>
    </properties>

    <!-- Include all necessary dependencies -->
    <dependencies>
        <!-- Spring Boot starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <!-- ... other dependencies ... -->
    </dependencies>
</project>
```

### 2. LSP Server Requirements

OpenCode automatically detects and installs `jdtls` for Java projects, but requires:

- **Java SDK 21+**: `jdtls` server requires Java 21 or higher
- **Build system**: Maven (`pom.xml`) or Gradle (`build.gradle`)
- **Project structure**: Standard Maven/Gradle directory layout

### 3. Verification

Test LSP configuration by running:

```bash
# For Gradle projects (preferred if already exists)
./gradlew compileJava

# For Maven projects  
mvn compile

# Check Java version
java -version
```

## Key Differences from Traditional IDEs

| Feature | Traditional IDE | OpenCode + LunarVim |
|---------|----------------|-------------------|
| Auto-detection | Automatic project detection | Requires explicit build file |
| Dependency resolution | Built-in dependency management | Requires Maven/Gradle configuration |
| Java version | Flexible SDK versions | Requires Java 21+ for jdtls |
| Project indexing | Automatic indexing | Manual build for dependency updates |

## Troubleshooting

### Common LSP Errors

1. **Import Resolution Errors**
   ```
   Cannot resolve symbol 'RabbitMQEventPublisher'
   ```
   **Solution**: Ensure `pom.xml` contains all required dependencies

2. **Interface Contract Errors**
   ```
   UserEventPublisherImpl is not abstract and does not override abstract method publishRaw(String,String)
   ```
   **Solution**: LSP is working - implement missing interface methods

3. **Type Resolution Issues**
   ```
   Cannot find symbol
   ```
   **Solution**: Run `./gradlew compileJava` to verify compilation

### Verification Commands

```bash
# Check if LSP server is working
echo "LSP active if compilation shows errors"

# Verify dependency resolution
./gradlew dependencies --configuration compileClasspath

# Test specific file compilation
javac -cp "$(./gradlew dependencies --configuration compileClasspath | grep -E '\.jar' | head -5 | tr '\n' ':')" src/main/java/your/file.java
```

## Benefits

Once properly configured:

1. **Real-time error detection**: LSP provides immediate feedback
2. **Interface contract validation**: Detects missing method implementations
3. **Type safety**: Identifies type mismatches and resolution issues
4. **Dependency validation**: Ensures all imports are resolvable

## Maintenance

- Keep dependencies updated in `pom.xml`
- Run `./gradlew build` regularly to verify LSP accuracy
- Ensure Java 21+ remains available in PATH
- Update OpenCode configuration when new dependencies are added

## Conclusion

While traditional IDEs provide more out-of-the-box Java support, OpenCode with proper LSP configuration offers equivalent functionality with the added benefits of terminal-based development and AI-assisted coding.