# Setup Instructions - Maven Not Found

## Issue
Maven is not installed on your system. You have two options:

## Option 1: Install Maven (Recommended)

### Windows Installation:

1. **Download Maven:**
   - Go to https://maven.apache.org/download.cgi
   - Download `apache-maven-3.9.5-bin.zip`

2. **Extract:**
   - Extract to `C:\Program Files\Apache\maven`

3. **Set Environment Variables:**
   - Open System Properties → Environment Variables
   - Add to System Variables:
     - Variable: `MAVEN_HOME`
     - Value: `C:\Program Files\Apache\maven`
   - Edit `Path` variable, add: `%MAVEN_HOME%\bin`

4. **Verify Installation:**
   ```cmd
   mvn -version
   ```

5. **Build the Project:**
   ```cmd
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```

## Option 2: Use IntelliJ IDEA or Eclipse

### IntelliJ IDEA:
1. Open IntelliJ IDEA
2. File → Open → Select the `backend` folder
3. IntelliJ will automatically detect the Maven project
4. Wait for dependencies to download
5. Right-click on `WeatherApplication.java` → Run

### Eclipse:
1. Open Eclipse
2. File → Import → Maven → Existing Maven Projects
3. Select the `backend` folder
4. Wait for dependencies to download
5. Right-click on project → Run As → Spring Boot App

## Option 3: Use Maven Wrapper (If Available)

If Maven Wrapper is configured:
```cmd
cd backend
mvnw.cmd clean install
mvnw.cmd spring-boot:run
```

## After Backend is Running

1. **Start Frontend:**
   ```cmd
   cd frontend
   npm install
   npm run dev
   ```

2. **Access Application:**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080

## Troubleshooting

### Lombok Not Working in IDE:

**IntelliJ IDEA:**
1. File → Settings → Plugins
2. Search for "Lombok"
3. Install Lombok plugin
4. Restart IntelliJ
5. File → Settings → Build → Compiler → Annotation Processors
6. Enable "Enable annotation processing"

**Eclipse:**
1. Download lombok.jar from https://projectlombok.org/download
2. Run: `java -jar lombok.jar`
3. Select Eclipse installation directory
4. Click Install/Update
5. Restart Eclipse

### Port Already in Use:

If port 8080 is busy, edit `backend/src/main/resources/application.properties`:
```properties
server.port=8081
```

Then update `frontend/.env.local`:
```
NEXT_PUBLIC_API_URL=http://localhost:8081
```

## Quick Test Without Building

If you want to test the frontend without the backend:

1. The frontend is complete and can run standalone
2. It will show connection errors when trying to fetch weather data
3. You can still see the UI and test the search functionality

```cmd
cd frontend
npm install
npm run dev
```

Visit http://localhost:3000 to see the beautiful UI!
