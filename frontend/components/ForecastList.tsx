'use client';

import React from 'react';
import { ForecastData } from '@/types/weather';
import { ForecastCard } from './ForecastCard';

interface ForecastListProps {
  forecast: ForecastData;
}

export const ForecastList: React.FC<ForecastListProps> = ({ forecast }) => {
  if (!forecast.forecasts || forecast.forecasts.length === 0) {
    return null;
  }

  return (
    <div className="w-full max-w-4xl mx-auto mt-6 animate-fade-in">
      <h2 className="text-2xl font-bold text-gray-800 mb-4">5-Day Forecast</h2>
      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4">
        {forecast.forecasts.map((day, index) => (
          <ForecastCard key={`${day.date}-${index}`} forecast={day} />
        ))}
      </div>
    </div>
  );
};
