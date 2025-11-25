'use client';

import React from 'react';
import { WeatherData } from '@/types/weather';
import { getWeatherIcon, getWeatherColor } from '@/lib/weatherIcons';
import { formatTemperature, getTemperatureColor } from '@/lib/temperature';
import { formatTime, getWindDirection } from '@/lib/dateTime';
import { Droplets, Wind, Gauge, Sunrise, Sunset, MapPin } from 'lucide-react';

interface CurrentWeatherProps {
  weather: WeatherData;
}

export const CurrentWeather: React.FC<CurrentWeatherProps> = ({ weather }) => {
  const WeatherIcon = getWeatherIcon(weather.weatherCondition, weather.weatherIcon);
  const iconColor = getWeatherColor(weather.weatherCondition);
  const tempColor = getTemperatureColor(weather.temperature);

  return (
    <div className="w-full max-w-4xl mx-auto mt-8 animate-fade-in">
      {/* Main Weather Card */}
      <div className="bg-white rounded-2xl shadow-xl p-8 mb-6">
        {/* Location */}
        <div className="flex items-center gap-2 text-gray-600 mb-4">
          <MapPin className="w-5 h-5" />
          <span className="text-lg font-medium">
            {weather.cityName}, {weather.country}
          </span>
        </div>

        {/* Main Temperature Display */}
        <div className="flex items-center justify-between mb-8">
          <div className="flex items-center gap-6">
            <WeatherIcon className={`w-24 h-24 ${iconColor}`} />
            <div>
              <div className={`text-6xl font-bold ${tempColor}`}>
                {Math.round(weather.temperature)}°
              </div>
              <div className="text-2xl text-gray-500 mt-1">
                {Math.round(weather.temperatureFahrenheit)}°F
              </div>
            </div>
          </div>
          <div className="text-right">
            <div className="text-2xl font-semibold text-gray-800 capitalize">
              {weather.weatherDescription}
            </div>
            <div className="text-gray-600 mt-2">
              Feels like {Math.round(weather.feelsLike)}°C / {Math.round(weather.feelsLikeFahrenheit)}°F
            </div>
          </div>
        </div>

        {/* Weather Details Grid */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <WeatherDetail
            icon={<Droplets className="w-5 h-5" />}
            label="Humidity"
            value={`${weather.humidity}%`}
          />
          <WeatherDetail
            icon={<Wind className="w-5 h-5" />}
            label="Wind"
            value={`${weather.windSpeed} m/s ${getWindDirection(weather.windDirection)}`}
          />
          <WeatherDetail
            icon={<Gauge className="w-5 h-5" />}
            label="Pressure"
            value={`${weather.pressure} hPa`}
          />
          <WeatherDetail
            icon={<Sunrise className="w-5 h-5" />}
            label="Sunrise"
            value={formatTime(weather.sunrise)}
          />
        </div>

        {/* Sunset */}
        <div className="mt-4 pt-4 border-t border-gray-200">
          <div className="flex items-center gap-2 text-gray-600">
            <Sunset className="w-5 h-5" />
            <span className="font-medium">Sunset:</span>
            <span>{formatTime(weather.sunset)}</span>
          </div>
        </div>
      </div>
    </div>
  );
};

interface WeatherDetailProps {
  icon: React.ReactNode;
  label: string;
  value: string;
}

const WeatherDetail: React.FC<WeatherDetailProps> = ({ icon, label, value }) => {
  return (
    <div className="bg-gray-50 rounded-lg p-4">
      <div className="flex items-center gap-2 text-gray-600 mb-1">
        {icon}
        <span className="text-sm font-medium">{label}</span>
      </div>
      <div className="text-lg font-semibold text-gray-800">{value}</div>
    </div>
  );
};
