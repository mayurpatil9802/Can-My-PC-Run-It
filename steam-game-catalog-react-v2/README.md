# Steam Game Catalog & Full Spec Viewer (React + Vite + Tailwind)

Designed specifically for Steam-style JSON records containing `name`, `header_image`, `pc_requirements`, `mac_requirements`, `linux_requirements`, `screenshots`, `genres`, `categories`, `platforms`, `price_overview`, `package_groups`, `ratings`, `metacritic`, `recommendations`, `supported_languages`, and `about_the_game` / `detailed_description`.

## Run Locally

```bash
unzip steam-game-catalog-react-v2.zip
cd steam-game-catalog-react-v2
npm install
npm run dev
```

## Connect to Your Database / API

1. Open `src/services/gamesApi.js`.
2. Set `const USE_SAMPLE_DATA = false;` and point `VITE_GAMES_API_URL` (or the `/api` proxy in `vite.config.js`) to your backend endpoint.
