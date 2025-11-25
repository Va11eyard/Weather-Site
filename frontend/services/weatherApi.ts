import axios, { AxiosError } from 'axios';
import { WeatherData, ForecastData, ApiError } from '@/types/weather';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

export class WeatherApiError extends Error {
  constructor(
    message: string,
    public statusCode?: number,
    public apiError?: ApiError
  ) {
    super(message);
    this.name = 'WeatherApiError';
  }
}

export const weatherApi = {
  async getCurrentWeather(city: string): Promise<WeatherData> {
    try {
      const response = await apiClient.get<WeatherData>('/api/weather/current', {
        params: { city },
      });
      return response.data;
    } catch (error) {
      throw handleApiError(error);
    }
  },

  async getForecast(city: string): Promise<ForecastData> {
    try {
      const response = await apiClient.get<ForecastData>('/api/weather/forecast', {
        params: { city },
      });
      return response.data;
    } catch (error) {
      throw handleApiError(error);
    }
  },
};

function handleApiError(error: unknown): WeatherApiError {
  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<ApiError>;
    
    if (axiosError.response) {
      // Server responded with error
      const apiError = axiosError.response.data;
      const statusCode = axiosError.response.status;
      
      let message = 'An error occurred while fetching weather data';
      
      if (statusCode === 404) {
        message = apiError.message || 'City not found. Please check the city name and try again.';
      } else if (statusCode === 400) {
        message = apiError.message || 'Invalid request. Please provide a valid city name.';
      } else if (statusCode === 502 || statusCode === 503) {
        message = 'Weather service is temporarily unavailable. Please try again later.';
      } else if (statusCode >= 500) {
        message = 'Server error. Please try again later.';
      } else if (apiError.message) {
        message = apiError.message;
      }
      
      return new WeatherApiError(message, statusCode, apiError);
    } else if (axiosError.request) {
      // Request made but no response received
      return new WeatherApiError(
        'Unable to connect to weather service. Please check your internet connection.',
        undefined
      );
    }
  }
  
  // Unknown error
  return new WeatherApiError('An unexpected error occurred. Please try again.');
}
