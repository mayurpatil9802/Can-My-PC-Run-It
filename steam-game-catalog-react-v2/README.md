# Steam Game Catalog & Standalone Chatbot (React + Vite + Tailwind)

Includes:
- **Master-Detail Game Catalog**: Lists games by header image & title and displays full Steam JSON specs upon selection.
- **Decoupled `<ChatBot />` Component (`src/components/ChatBot.jsx`)**:
  - Opens in a slide-over drawer when clicking the **Chatbot** button in the catalog header.
  - Renders standalone without loading the catalog when visiting `#/chatbot`, `/chatbot`, or `?view=chatbot`.

## Run Locally

```bash
unzip steam-game-catalog-react-v3.zip
cd steam-game-catalog-react-v3
npm install
npm run dev
```

- Full Catalog + Drawer: `http://localhost:5173/`
- Chatbot Only URL: `http://localhost:5173/#/chatbot`
