import { SAMPLE_GAMES } from '../data/sampleGames';

// Set to false when fetching directly from your Java Spring Boot backend
const USE_SAMPLE_DATA = true;
const API_ENDPOINT = import.meta.env.VITE_GAMES_API_URL || '/api/v1/games';

export async function fetchSteamGames() {
  if (USE_SAMPLE_DATA) {
    await new Promise((resolve) => setTimeout(resolve, 150));
    return SAMPLE_GAMES;
  }

  const res = await fetch(API_ENDPOINT);
  if (!res.ok) {
    throw new Error(`HTTP ${res.status} while loading games`);
  }
  const data = await res.json();
  if (Array.isArray(data)) return data;
  if (Array.isArray(data.games)) return data.games;
  if (Array.isArray(data.content)) return data.content;
  if (data && typeof data === 'object') return Object.values(data);
  return [];
}
