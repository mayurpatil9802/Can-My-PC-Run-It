const API_ENDPOINT = import.meta.env.VITE_GAMES_API_URL || '/api/v1/games';

async function requestJson(url, signal) {
  const response = await fetch(url, { signal });
  if (!response.ok) {
    throw new Error(`HTTP ${response.status} while requesting ${url}`);
  }
  return response.json();
}

export async function fetchSteamGames({ page = 0, size = 20, signal } = {}) {
  const url = new URL(API_ENDPOINT, window.location.origin);
  url.searchParams.set('page', page);
  url.searchParams.set('size', size);

  const data = await requestJson(url, signal);
  const games = Array.isArray(data) ? data : data?.games || data?.content || [];
  return {
    games,
    page: Number.isInteger(data?.page) ? data.page : page,
    size: Number.isInteger(data?.size) ? data.size : size,
    total: Number.isFinite(data?.total_elements)
      ? data.total_elements
      : Number.isFinite(data?.total)
      ? data.total
      : games.length,
    totalPages: Number.isInteger(data?.total_pages)
      ? data.total_pages
      : Math.max(1, Math.ceil(games.length / size)),
  };
}

export function fetchGameDetails(appId, { signal } = {}) {
  return requestJson(`${API_ENDPOINT.replace(/\/$/, '')}/${encodeURIComponent(appId)}`, signal);
}
