import { SAMPLE_GAMES } from '../data/sampleGames';

// Set to false when fetching directly from your backend/DB endpoint
const USE_SAMPLE_DATA = false;
const API_ENDPOINT = import.meta.env.VITE_GAMES_API_URL || '/api/v1/games';

/**
 * Loads game records matching the Steam JSON schema from your backend or local sample data.
 */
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
  if (data && typeof data === 'object') return Object.values(data);
  return [];
}

/**
 * Fetch full detail for a single game by Steam appId.
 */
export async function fetchGameDetail(appId) {
  const res = await fetch(`${API_ENDPOINT}/${appId}`);
  if (!res.ok) {
    if (res.status === 404) {
      return null;
    }
    throw new Error(`HTTP ${res.status} while loading game detail`);
  }
  return res.json();
}
