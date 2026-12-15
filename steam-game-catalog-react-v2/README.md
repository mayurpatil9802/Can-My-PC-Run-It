# Steam Game Catalog & Standalone Chatbot (React + Vite + Tailwind)

Includes:
- **Master-Detail Game Catalog**: Lists games by header image & title and displays full Steam JSON specs upon selection.
- **Decoupled `<ChatBot />` Component (`src/components/ChatBot.jsx`)**:
  - Opens in a slide-over drawer when clicking the **Chatbot** button in the catalog header.
  - Renders standalone without loading the catalog when visiting `#/chatbot`, `/chatbot`, or `?view=chatbot`.

## Run Locally

```bash
npm install
npm run dev
```

- Full Catalog + Drawer: `http://localhost:5173/`
- Chatbot Only URL: `http://localhost:5173/#/chatbot`

The UI requests game pages from `GET /api/v1/games?page=0&size=20`, loads the selected game's full record from `GET /api/v1/games/{appid}`, and streams chat from `POST /api/chat`. Vite proxies these paths to the games service on port `8081` and chatbot service on port `8083`. Start both services before using the catalog or chat. Override the browser API paths with `VITE_GAMES_API_URL` or `VITE_CHAT_API_URL` when needed.
