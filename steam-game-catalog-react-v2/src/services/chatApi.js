const CHAT_API_ENDPOINT = import.meta.env.VITE_CHAT_API_URL || '/api/chat';

function readEvent(frame) {
  const data = frame
    .split(/\r?\n/)
    .filter((line) => line.startsWith('data:'))
    .map((line) => line.slice(5).replace(/^ /, ''))
    .join('\n');
  return data || null;
}

export async function streamChatResponse(payload, onMessage) {
  const response = await fetch(CHAT_API_ENDPOINT, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Accept: 'text/event-stream',
    },
    body: JSON.stringify(payload),
  });

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || `Chat request failed with HTTP ${response.status}`);
  }
  if (!response.body) {
    throw new Error('The chat service returned an empty response stream.');
  }

  const reader = response.body.getReader();
  const decoder = new TextDecoder();
  let buffer = '';
  let receivedMessage = false;

  const emit = (message) => {
    receivedMessage = true;
    onMessage(message);
  };

  const dispatchFrames = () => {
    const frames = buffer.split(/\r?\n\r?\n/);
    buffer = frames.pop() || '';
    frames.forEach((frame) => {
      const message = readEvent(frame);
      if (message !== null) emit(message);
    });
  };

  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    buffer += decoder.decode(value, { stream: true });
    dispatchFrames();
  }

  buffer += decoder.decode();
  if (buffer.trim()) {
    const message = readEvent(buffer);
    if (message !== null) emit(message);
  }
  if (!receivedMessage) {
    throw new Error('The chat service completed without sending a response.');
  }
}
