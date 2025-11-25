'use client';

import React from 'react';
import { DailyForecast } from '@/types/weather';
import { getWeatherIcon, getWeatherColor } from '@/lib/weatherIcons';
import { formatDate } from '@/lib/dateTime';

interface ForecastCardProps {
  forecast: DailyForecast;
}

export const ForecastCard: React.FC<ForecastCardProps> = ({ forecast }) => {
  const WeatherIcon = getWeatherIcon(forecast.weatherCondition, forecast.weatherIcon);
  const iconColor = getWeatherColor(forecast.weatherCondition);

  return (
    <div className="bg-white rounded-lg shadow-md p-4 hover:shadow-lg transition-shadow">
      <div className="text-center">
        {/* Date */}
        <div className="text-sm font-semibold text-gray-700 mb-3">
          {formatDate(forecast.date)}
        </div>

        {/* Weather Icon */}
        <div className="flex justify-center mb-3">
          <WeatherIcon className={`w-12 h-12 ${iconColor}`} />
        </div>

        {/* Weather Description */}
        <div className="text-sm text-gray-600 capitalize mb-3">
          {forecast.weatherDescription}
        </div>

        {/* Temperature Range */}
        <div className="flex items-center justify-center gap-2 mb-2">
          <span className="text-lg font-bold text-gray-800">
            {Math.round(forecast.tempMax)}°
          </span>
          <span className="text-gray-400">/</span>
          <span className="text-lg text-gray-600">
            {Math.round(forecast.tempMin)}°
          </span>
        </div>

        {/* Fahrenheit */}
        <div className="text-xs text-gray-500">
          {Math.round(forecast.tempMaxFahrenheit)}° / {Math.round(forecast.tempMinFahrenheit)}°F
        </div>

        {/* Additional Info */}
        <div className="mt-3 pt-3 border-t border-gray-200 text-xs text-gray-600 space-y-1">
          <div>Humidity: {forecast.humidity}%</div>
          <div>Wind: {forecast.windSpeed.toFixed(1)} m/s</div>
        </div>
      </div>
    </div>
  );
};
