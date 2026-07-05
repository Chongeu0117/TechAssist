# LangChain4j Dependencies Setup

Since this is an Ant-based NetBeans project, dependencies need to be manually downloaded.

## Required JAR Files (Place in `lib/` directory)

### Core LangChain4j
1. **langchain4j-0.35.0.jar**
   - Download: https://repo1.maven.org/maven2/dev/langchain4j/langchain4j/0.35.0/langchain4j-0.35.0.jar

2. **langchain4j-open-ai-0.35.0.jar**
   - Download: https://repo1.maven.org/maven2/dev/langchain4j/langchain4j-open-ai/0.35.0/langchain4j-open-ai-0.35.0.jar

### Dependencies
3. **gson-2.10.1.jar** (JSON parsing)
   - Download: https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar

4. **okhttp-4.12.0.jar** (HTTP client)
   - Download: https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/4.12.0/okhttp-4.12.0.jar

5. **okio-3.6.0.jar** (okhttp dependency)
   - Download: https://repo1.maven.org/maven2/com/squareup/okio/okio-jvm/3.6.0/okio-jvm-3.6.0.jar

6. **kotlin-stdlib-1.9.10.jar** (okhttp dependency)
   - Download: https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/1.9.10/kotlin-stdlib-1.9.10.jar

7. **slf4j-api-2.0.9.jar** (Logging)
   - Download: https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar

8. **slf4j-simple-2.0.9.jar** (Simple logger implementation)
   - Download: https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar

## Auto-Download Script

Run this PowerShell script from the project root to download all JARs automatically:

```powershell
# Save URLs
$jars = @{
    "langchain4j-0.35.0.jar" = "https://repo1.maven.org/maven2/dev/langchain4j/langchain4j/0.35.0/langchain4j-0.35.0.jar"
    "langchain4j-open-ai-0.35.0.jar" = "https://repo1.maven.org/maven2/dev/langchain4j/langchain4j-open-ai/0.35.0/langchain4j-open-ai-0.35.0.jar"
    "gson-2.10.1.jar" = "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"
    "okhttp-4.12.0.jar" = "https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/4.12.0/okhttp-4.12.0.jar"
    "okio-jvm-3.6.0.jar" = "https://repo1.maven.org/maven2/com/squareup/okio/okio-jvm/3.6.0/okio-jvm-3.6.0.jar"
    "kotlin-stdlib-1.9.10.jar" = "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/1.9.10/kotlin-stdlib-1.9.10.jar"
    "slf4j-api-2.0.9.jar" = "https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar"
    "slf4j-simple-2.0.9.jar" = "https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar"
}

# Download each JAR
foreach ($jar in $jars.GetEnumerator()) {
    $output = "lib/$($jar.Key)"
    Write-Host "Downloading $($jar.Key)..."
    Invoke-WebRequest -Uri $jar.Value -OutFile $output
    Write-Host "✓ Downloaded $($jar.Key)"
}

Write-Host "`n✓ All dependencies downloaded successfully!"
```
