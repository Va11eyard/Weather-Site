'use client';

import React, { useState, FormEvent } from 'react';
import { Search } from 'lucide-react';

interface SearchBarProps {
  onSearch: (city: string) => void;
  isLoading: boolean;
}

export const SearchBar: React.FC<SearchBarProps> = ({ onSearch, isLoading }) => {
  const [city, setCity] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    
    const trimmedCity = city.trim();
    
    if (!trimmedCity) {
      setError('Please enter a city name');
      return;
    }
    
    setError('');
    onSearch(trimmedCity);
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setCity(e.target.value);
    if (error) setError('');
  };

  return (
    <div className="w-full max-w-2xl mx-auto">
      <form onSubmit={handleSubmit} className="relative">
        <div className="relative">
          <input
            type="text"
            value={city}
            onChange={handleInputChange}
            placeholder="Enter city name..."
            disabled={isLoading}
            className={`w-full px-6 py-4 pr-14 text-lg rounded-lg border-2 transition-all
              ${error ? 'border-red-500 focus:border-red-600' : 'border-gray-300 focus:border-primary'}
              focus:outline-none focus:ring-2 focus:ring-primary/20
              disabled:bg-gray-100 disabled:cursor-not-allowed`}
          />
          <button
            type="submit"
            disabled={isLoading}
            className="absolute right-2 top-1/2 -translate-y-1/2 p-2 rounded-md
              bg-primary text-white hover:bg-primary/90 transition-colors
              disabled:bg-gray-400 disabled:cursor-not-allowed"
          >
            <Search className="w-6 h-6" />
          </button>
        </div>
        {error && (
          <p className="mt-2 text-sm text-red-600">{error}</p>
        )}
      </form>
    </div>
  );
};
