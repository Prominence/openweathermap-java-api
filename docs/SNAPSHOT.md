### Development policy
* **2.x** was developed without AI assistance.
* **3.0 and later** are developed with AI assistance.

### Current line
* Released: **[3.0.0](Release_3.0.0.md)**
* In development (`dev`): **`3.0.1-SNAPSHOT`**

### Maven coordinates (SNAPSHOT)

```xml
<dependency>
    <groupId>com.github.prominence</groupId>
    <artifactId>openweathermap-api</artifactId>
    <version>3.0.1-SNAPSHOT</version>
</dependency>
```

```xml
<repositories>
    <repository>
        <id>central-snapshots</id>
        <url>https://central.sonatype.com/repository/maven-snapshots/</url>
        <releases><enabled>false</enabled></releases>
        <snapshots><enabled>true</enabled></snapshots>
    </repository>
</repositories>
```

### Gradle coordinates (SNAPSHOT)

```groovy
implementation 'com.github.prominence:openweathermap-api:3.0.1-SNAPSHOT'

repositories {
    maven {
        url 'https://central.sonatype.com/repository/maven-snapshots/'
        mavenContent { snapshotsOnly() }
    }
}
```

Usage and API details for the released line: [Release_3.0.0.md](Release_3.0.0.md).  
Migration from 2.x: [Migration_2.x_to_3.0.md](Migration_2.x_to_3.0.md).
