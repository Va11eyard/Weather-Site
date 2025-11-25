export interface WeatherData {
  cityName: string;
  country: string;
  temperature: number;
  temperatureFahrenheit: number;
  feelsLike: number;
  feelsLikeFahrenheit: number;
  tempMin: number;
  tempMax: number;
  humidity: number;
  pressure: number;
  windSpeed: number;
  windDirection: number;
  weatherCondition: string;
  weatherDescription: string;
  weatherIcon: string;
  sunrise: number;
  sunset: number;
  timestamp: number;
}

export interface DailyForecast {
  date: string;
  tempMin: number;
  tempMax: number;
  tempMinFahrenheit: number;
  tempMaxFahrenheit: number;
  weatherCondition: string;
  weatherDescription: string;
  weatherIcon: string;
  humidity: number;
  windSpeed: number;
}

export interface ForecastData {
  cityName: string;
  country: string;
  forecasts: DailyForecast[];
}

export interface ApiError {
  timestamp: number;
  status: number;
  error: string;
  message: string;
  path: string;
}
