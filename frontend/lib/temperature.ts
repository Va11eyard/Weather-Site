export function celsiusToFahrenheit(celsius: number): number {
  return (celsius * 9 / 5) + 32;
}

export function fahrenheitToCelsius(fahrenheit: number): number {
  return (fahrenheit - 32) * 5 / 9;
}

export function formatTemperature(temp: number, unit: 'C' | 'F' = 'C'): string {
  return `${Math.round(temp)}°${unit}`;
}

export function getTemperatureColor(tempCelsius: number): string {
  if (tempCelsius >= 30) return 'text-red-600';
  if (tempCelsius >= 20) return 'text-orange-500';
  if (tempCelsius >= 10) return 'text-yellow-600';
  if (tempCelsius >= 0) return 'text-blue-400';
  return 'text-blue-600';
}

export function getTemperatureBackgroundColor(tempCelsius: number): string {
  if (tempCelsius >= 30) return 'from-red-400 to-orange-400';
  if (tempCelsius >= 20) return 'from-orange-400 to-yellow-400';
  if (tempCelsius >= 10) return 'from-yellow-400 to-green-400';
  if (tempCelsius >= 0) return 'from-blue-400 to-cyan-400';
  return 'from-blue-600 to-blue-400';
}
