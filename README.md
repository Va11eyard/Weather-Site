# Weather Application

A beautiful, full-stack weather application built with Java Spring Boot, Next.js, React, TypeScript, and Shadcn UI. Get accurate weather information and 5-day forecasts for any city worldwide.

## Features

- 🌤️ **Current Weather**: Real-time weather data with temperature, humidity, wind speed, and more
- 📅 **5-Day Forecast**: Detailed weather predictions for the next 5 days
- 🎨 **Beautiful UI**: Modern, responsive design with Shadcn UI components
- 🌡️ **Dual Units**: Temperature displayed in both Celsius and Fahrenheit
- 🔄 **Error Handling**: Graceful error handling with retry functionality
- 📱 **Responsive**: Works seamlessly on desktop, tablet, and mobile devices
- ⚡ **Fast**: Optimized performance with Next.js and Spring Boot

## Tech Stack

### Backend
- **Java 17+**
- **Spring Boot 3.x**
- **Maven** - Dependency management
- **Lombok** - Reduce boilerplate code
- **JUnit 5 & jqwik** - Testing with property-based tests

### Frontend
- **Next.js 14+** - React framework with App Router
- **React 18+** - UI library
- **TypeScript 5+** - Type safety
- **Tailwind CSS** - Styling
- **Shadcn UI** - UI components
- **Axios** - HTTP client
- **Lucide React** - Icons
- **fast-check** - Property-based testing

### External API
- **OpenWeatherMap API** - Weather data provider

## Prerequisites

- **Java 17 or higher**
- **Node.js 18 or higher**
- **npm or yarn**
- **Maven** (or use included Maven Wrapper)
- **OpenWeatherMap API Key** (included: `91d51315e915f1c61cd2dd6a09b22070`)

## Installation & Setup

### Backend Setup

1. Navigate to the backend directory:
```bash
cd backend
```

2. Configure environment variables (optional):
   - The API key is already configured in `application.properties`
   - To use a different API key, set the environment variable:
```bash
export OPENWEATHER_API_KEY=your_api_key_here
```

3. Build the project:
```bash
mvn clean install
```

4. Run the application:
```bash
mvn spring-boot:run
```

The backend API will start on `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Configure environment variables:
   - The `.env.local` file is already configured
   - To change the API URL, edit `.env.local`:
```
NEXT_PUBLIC_API_URL=http://localhost:8080
```

4. Run the development server:
```bash
npm run dev
```

The frontend will start on `http://localhost:3000`

## Usage

1. **Start the Backend**: Make sure the Spring Boot backend is running on port 8080
2. **Start the Frontend**: Launch the Next.js development server on port 3000
3. **Open Browser**: Navigate to `http://localhost:3000`
4. **Search**: Enter any city name (e.g., "London", "Paris", "Tokyo") and press Enter
5. **View Weather**: See current weather conditions and 5-day forecast

## API Endpoints

### Backend REST API

#### Get Current Weather
```
GET /api/weather/current?city={cityName}
```

**Response:**
```json
{
  "cityName": "London",
  "country": "GB",
  "temperature": 15.0,
  "temperatureFahrenheit": 59.0,
  "feelsLike": 14.0,
  "humidity": 70,
  "pressure": 1013,
  "windSpeed": 5.5,
  "windDirection": 180,
  "weatherCondition": "Clear",
  "weatherDescription": "clear sky",
  "weatherIcon": "01d",
  "sunrise": 1699999000,
  "sunset": 1700040000,
  "timestamp": 1700000000
}
```

#### Get 5-Day Forecast
```
GET /api/weather/forecast?city={cityName}
```

**Response:**
```json
{
  "cityName": "London",
  "country": "GB",
  "forecasts": [
    {
      "date": "2024-01-15",
      "tempMin": 12.0,
      "tempMax": 18.0,
      "tempMinFahrenheit": 53.6,
      "tempMaxFahrenheit": 64.4,
      "weatherCondition": "Clear",
      "weatherDescription": "clear sky",
      "weatherIcon": "01d",
      "humidity": 65,
      "windSpeed": 5.0
    }
  ]
}
```

## Testing

### Backend Tests

Run all tests:
```bash
cd backend
mvn test
```

The backend includes:
- **Unit Tests**: Testing individual components
- **Integration Tests**: Testing REST endpoints
- **Property-Based Tests**: Testing with jqwik (100+ iterations per property)

### Frontend Tests

Run tests:
```bash
cd frontend
npm test
```

## Project Structure

```
weather-app/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/weather/
│   │   │   │   ├── controller/     # REST controllers
│   │   │   │   ├── service/        # Business logic
│   │   │   │   ├── dto/            # Data transfer objects
│   │   │   │   ├── exception/      # Custom exceptions
│   │   │   │   └── config/         # Configuration
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/                   # Tests
│   └── pom.xml
│
├── frontend/
│   ├── app/                        # Next.js app directory
│   │   ├── layout.tsx
│   │   ├── page.tsx               # Main page
│   │   └── globals.css
│   ├── components/                 # React components
│   │   ├── SearchBar.tsx
│   │   ├── CurrentWeather.tsx
│   │   ├── ForecastCard.tsx
│   │   ├── ForecastList.tsx
│   │   ├── ErrorDisplay.tsx
│   │   └── LoadingSpinner.tsx
│   ├── services/                   # API services
│   │   └── weatherApi.ts
│   ├── types/                      # TypeScript types
│   │   └── weather.ts
│   ├── lib/                        # Utilities
│   │   ├── utils.ts
│   │   ├── weatherIcons.tsx
│   │   ├── temperature.ts
│   │   └── dateTime.ts
│   ├── package.json
│   ├── tsconfig.json
│   └── tailwind.config.ts
│
└── README.md
```

## Environment Variables

### Backend (`backend/src/main/resources/application.properties`)
```properties
server.port=8080
openweather.api.key=91d51315e915f1c61cd2dd6a09b22070
openweather.api.base-url=https://api.openweathermap.org/data/2.5
cors.allowed-origins=http://localhost:3000
```

### Frontend (`frontend/.env.local`)
```
NEXT_PUBLIC_API_URL=http://localhost:8080
```

## Building for Production

### Backend
```bash
cd backend
mvn clean package
java -jar target/weather-api-1.0.0.jar
```

### Frontend
```bash
cd frontend
npm run build
npm start
```

## Troubleshooting

### Backend Issues

**Port 8080 already in use:**
- Change the port in `application.properties`: `server.port=8081`
- Update frontend `.env.local` to match

**Maven not found:**
- Use the Maven Wrapper: `./mvnw` (Linux/Mac) or `mvnw.cmd` (Windows)

### Frontend Issues

**Module not found errors:**
- Delete `node_modules` and reinstall: `rm -rf node_modules && npm install`

**API connection errors:**
- Ensure backend is running on the correct port
- Check `.env.local` has the correct API URL
- Verify CORS is configured correctly in backend

## License

This project is open source and available under the MIT License.

## Acknowledgments

- Weather data provided by [OpenWeatherMap](https://openweathermap.org/)
- UI components from [Shadcn UI](https://ui.shadcn.com/)
- Icons from [Lucide](https://lucide.dev/)
