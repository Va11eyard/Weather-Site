'use client';

import { useState } from 'react';
import { SearchBar } from '@/components/SearchBar';
import { CurrentWeather } from '@/components/CurrentWeather';
import { ForecastList } from '@/components/ForecastList';
import { ErrorDisplay } from '@/components/ErrorDisplay';
import { LoadingSpinner } from '@/components/LoadingSpinner';
import { weatherApi, WeatherApiError } from '@/services/weatherApi';
import { WeatherData, ForecastData } from '@/types/weather';
import { getTemperatureBackgroundColor } from '@/lib/temperature';

export default function Home() {
  const [weather, setWeather] = useState<WeatherData | null>(null);
  const [forecast, setForecast] = useState<ForecastData | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [lastSearchedCity, setLastSearchedCity] = useState<string>('');

  const handleSearch = async (city: string) => {
    setLoading(true);
    setError(null);
    setLastSearchedCity(city);

    try {
      // Fetch both current weather and forecast
      const [weatherData, forecastData] = await Promise.all([
        weatherApi.getCurrentWeather(city),
        weatherApi.getForecast(city).catch(() => null), // Graceful degradation for forecast
      ]);

      setWeather(weatherData);
      setForecast(forecastData);
    } catch (err) {
      if (err instanceof WeatherApiError) {
        setError(err.message);
      } else {
        setError('An unexpected error occurred. Please try again.');
      }
      setWeather(null);
      setForecast(null);
    } finally {
      setLoading(false);
    }
  };

  const handleRetry = () => {
    if (lastSearchedCity) {
      handleSearch(lastSearchedCity);
    }
  };

  const bgGradient = weather
    ? getTemperatureBackgroundColor(weather.temperature)
    : 'from-blue-400 to-blue-600';

  return (
    <main className="min-h-screen bg-gradient-to-br from-blue-50 to-blue-100">
      {/* Header with gradient */}
      <div className={`bg-gradient-to-r ${bgGradient} text-white py-12 px-4 shadow-lg transition-all duration-500`}>
        <div className="container mx-auto">
          <h1 className="text-4xl md:text-5xl font-bold text-center mb-2">
            Weather Forecast
          </h1>
          <p className="text-center text-blue-50 text-lg">
            Get accurate weather information for any city
          </p>
        </div>
      </div>

      {/* Main Content */}
      <div className="container mx-auto px-4 py-8">
        {/* Search Bar */}
        <SearchBar onSearch={handleSearch} isLoading={loading} />

        {/* Loading State */}
        {loading && (
          <div className="mt-8">
            <LoadingSpinner />
          </div>
        )}

        {/* Error State */}
        {error && !loading && (
          <ErrorDisplay message={error} onRetry={handleRetry} />
        )}

        {/* Weather Display */}
        {weather && !loading && !error && (
          <>
            <CurrentWeather weather={weather} />
            {forecast && <ForecastList forecast={forecast} />}
          </>
        )}

        {/* Initial State */}
        {!weather && !loading && !error && (
          <div className="text-center mt-16 text-gray-600">
            <p className="text-xl">Enter a city name to get started</p>
            <p className="text-sm mt-2">Try searching for London, Paris, Tokyo, or your city!</p>
          </div>
        )}
      </div>

      {/* Footer */}
      <footer className="mt-16 py-6 text-center text-gray-600 text-sm">
        <p>Weather data provided by OpenWeatherMap</p>
      </footer>
    </main>
  );
}
