# Environment Setup Guide

This guide explains how to configure environment variables for the Weather Application.

## Quick Setup

### Backend

The backend is already configured with a working API key in `application.properties`. No additional setup needed for development!

**Default Configuration:**
- API Key: `91d51315e915f1c61cd2dd6a09b22070` (included)
- Server Port: `8080`
- CORS Origins: `http://localhost:3000`

### Frontend

The frontend is already configured in `.env.local`:
- Backend API URL: `http://localhost:8080`

**You can start developing immediately!**

---

## Custom Configuration (Optional)

If you want to use your own API key or change settings:

### Backend Environment Variables

**Option 1: Using application.properties (Current Setup)**

Edit `backend/src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# OpenWeatherMap API Configuration
openweather.api.key=your_api_key_here
openweather.api.base-url=https://api.openweathermap.org/data/2.5

# CORS Configuration
cors.allowed-origins=http://localhost:3000
```

**Option 2: Using System Environment Variables**

Set these environment variables in your system or IDE:

```bash
# Windows (PowerShell)
$env:OPENWEATHER_API_KEY="your_api_key_here"
$env:SERVER_PORT="8080"
$env:CORS_ALLOWED_ORIGINS="http://localhost:3000"

# Windows (CMD)
set OPENWEATHER_API_KEY=your_api_key_here
set SERVER_PORT=8080
set CORS_ALLOWED_ORIGINS=http://localhost:3000

# Linux/Mac
export OPENWEATHER_API_KEY="your_api_key_here"
export SERVER_PORT=8080
export CORS_ALLOWED_ORIGINS="http://localhost:3000"
```

**Option 3: Using .env file (with Spring Boot Dotenv)**

1. Create `backend/.env` file (already in .gitignore):
```
OPENWEATHER_API_KEY=your_api_key_here
SERVER_PORT=8080
CORS_ALLOWED_ORIGINS=http://localhost:3000
```

2. Add dependency to `pom.xml`:
```xml
<dependency>
    <groupId>me.paulschwarz</groupId>
    <artifactId>spring-dotenv</artifactId>
    <version>4.0.0</version>
</dependency>
```

### Frontend Environment Variables

Edit `frontend/.env.local`:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
```

**Important:** 
- Variables prefixed with `NEXT_PUBLIC_` are exposed to the browser
- Never put sensitive information in `NEXT_PUBLIC_` variables
- The `.env.local` file is already in `.gitignore`

---

## Getting Your Own API Key

If you want to use your own OpenWeatherMap API key:

1. **Sign Up:**
   - Go to https://openweathermap.org/api
   - Click "Sign Up" and create a free account

2. **Get API Key:**
   - After signing in, go to https://home.openweathermap.org/api_keys
   - Copy your API key

3. **Update Configuration:**
   - Replace the API key in `backend/src/main/resources/application.properties`
   - Or set the `OPENWEATHER_API_KEY` environment variable

4. **Wait for Activation:**
   - New API keys may take 10-15 minutes to activate
   - You'll receive an email when it's ready

---

## Environment Files Structure

```
weather-app/
├── .env.example              # Root example (documentation)
├── .gitignore               # Ignores .env files
│
├── backend/
│   ├── .env.example         # Backend example
│   ├── .env                 # Your backend config (not in git)
│   └── src/main/resources/
│       └── application.properties  # Default config (has working API key)
│
└── frontend/
    ├── .env.example         # Frontend example
    └── .env.local          # Your frontend config (not in git)
```

---

## Security Best Practices

### ✅ DO:
- Use `.env.example` files to document required variables
- Keep `.env` and `.env.local` files in `.gitignore`
- Use environment variables for sensitive data in production
- Rotate API keys periodically

### ❌ DON'T:
- Commit `.env` files with real API keys to git
- Share API keys in public repositories
- Use production keys in development
- Hardcode sensitive data in source code

---

## IDE Configuration

### IntelliJ IDEA

1. **Run Configuration:**
   - Run → Edit Configurations
   - Select your Spring Boot application
   - Environment Variables → Add:
     - `OPENWEATHER_API_KEY=your_key`
     - `SERVER_PORT=8080`

2. **Or use .env plugin:**
   - Install "EnvFile" plugin
   - Configure to load `.env` file

### VS Code

1. **Create `.vscode/launch.json`:**
```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Spring Boot",
      "request": "launch",
      "mainClass": "com.weather.WeatherApplication",
      "env": {
        "OPENWEATHER_API_KEY": "your_key_here",
        "SERVER_PORT": "8080"
      }
    }
  ]
}
```

### Eclipse

1. **Run Configurations:**
   - Run → Run Configurations
   - Select your application
   - Environment tab → New
   - Add variables

---

## Troubleshooting

### Backend Issues

**"Invalid API key" error:**
- Check if your API key is correct
- Wait 10-15 minutes for new keys to activate
- Verify the key is set in `application.properties` or environment variables

**Port already in use:**
- Change `server.port` in `application.properties`
- Update `NEXT_PUBLIC_API_URL` in frontend `.env.local`

### Frontend Issues

**"Failed to fetch" error:**
- Ensure backend is running on the correct port
- Check `NEXT_PUBLIC_API_URL` in `.env.local`
- Verify CORS is configured correctly in backend

**Environment variables not loading:**
- Restart the Next.js dev server after changing `.env.local`
- Ensure variable names start with `NEXT_PUBLIC_`
- Check for typos in variable names

---

## Production Deployment

### Backend

**Heroku:**
```bash
heroku config:set OPENWEATHER_API_KEY=your_key
heroku config:set CORS_ALLOWED_ORIGINS=https://your-frontend.com
```

**AWS/Azure/GCP:**
- Use their respective environment variable/secrets management services
- Never commit production keys to git

### Frontend

**Vercel:**
```bash
vercel env add NEXT_PUBLIC_API_URL
```

**Netlify:**
- Site Settings → Environment Variables
- Add `NEXT_PUBLIC_API_URL`

---

## Summary

**For Development (Default Setup):**
- ✅ Backend: Already configured with working API key
- ✅ Frontend: Already configured in `.env.local`
- ✅ Just run and start developing!

**For Custom Setup:**
- Copy `.env.example` files to `.env` or `.env.local`
- Fill in your values
- Restart applications

**For Production:**
- Use environment variables or secrets management
- Never commit sensitive data to git
- Follow security best practices
