import { 
  Sun, 
  Cloud, 
  CloudRain, 
  CloudSnow, 
  CloudDrizzle,
  CloudLightning,
  CloudFog,
  Wind,
  LucideIcon
} from 'lucide-react';

export function getWeatherIcon(condition: string, iconCode?: string): LucideIcon {
  const conditionLower = condition.toLowerCase();
  
  // Map based on OpenWeatherMap condition codes
  if (iconCode) {
    if (iconCode.startsWith('01')) return Sun;
    if (iconCode.startsWith('02')) return Cloud;
    if (iconCode.startsWith('03') || iconCode.startsWith('04')) return Cloud;
    if (iconCode.startsWith('09')) return CloudDrizzle;
    if (iconCode.startsWith('10')) return CloudRain;
    if (iconCode.startsWith('11')) return CloudLightning;
    if (iconCode.startsWith('13')) return CloudSnow;
    if (iconCode.startsWith('50')) return CloudFog;
  }
  
  // Fallback to condition name
  if (conditionLower.includes('clear') || conditionLower.includes('sunny')) {
    return Sun;
  }
  if (conditionLower.includes('cloud')) {
    return Cloud;
  }
  if (conditionLower.includes('rain')) {
    return CloudRain;
  }
  if (conditionLower.includes('drizzle')) {
    return CloudDrizzle;
  }
  if (conditionLower.includes('snow')) {
    return CloudSnow;
  }
  if (conditionLower.includes('thunder') || conditionLower.includes('storm')) {
    return CloudLightning;
  }
  if (conditionLower.includes('fog') || conditionLower.includes('mist') || conditionLower.includes('haze')) {
    return CloudFog;
  }
  if (conditionLower.includes('wind')) {
    return Wind;
  }
  
  // Default
  return Cloud;
}

export function getWeatherColor(condition: string): string {
  const conditionLower = condition.toLowerCase();
  
  if (conditionLower.includes('clear') || conditionLower.includes('sunny')) {
    return 'text-yellow-500';
  }
  if (conditionLower.includes('cloud')) {
    return 'text-gray-400';
  }
  if (conditionLower.includes('rain') || conditionLower.includes('drizzle')) {
    return 'text-blue-500';
  }
  if (conditionLower.includes('snow')) {
    return 'text-blue-200';
  }
  if (conditionLower.includes('thunder') || conditionLower.includes('storm')) {
    return 'text-purple-600';
  }
  if (conditionLower.includes('fog') || conditionLower.includes('mist')) {
    return 'text-gray-300';
  }
  
  return 'text-gray-400';
}
