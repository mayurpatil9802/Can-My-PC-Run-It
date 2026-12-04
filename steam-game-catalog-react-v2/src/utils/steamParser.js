/**
 * Strips HTML tags from Steam requirement/language strings safely for clean UI display.
 */
export function cleanSteamHtml(htmlString) {
  if (!htmlString || typeof htmlString !== 'string') return '';
  return htmlString
    .replace(/<br\s*\/?>/gi, '\n')
    .replace(/<\/p>/gi, '\n')
    .replace(/<\/li>/gi, '\n')
    .replace(/<[^>]*>/g, '')
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}

/**
 * Extracts Minimum and Recommended blocks from Steam's pc_requirements object.
 */
export function parsePcRequirements(pcReq) {
  if (!pcReq) return { minimum: '', recommended: '' };
  return {
    minimum: cleanSteamHtml(pcReq.minimum || ''),
    recommended: cleanSteamHtml(pcReq.recommended || ''),
  };
}

/**
 * Checks if a user's PC spec meets a requirement string or numeric threshold.
 * Returns { status: 'pass' | 'warn' | 'fail' | 'unknown', reason: string }
 */
export function checkUserPcAgainstGame(game, userPc) {
  if (!userPc) return { status: 'unknown', reason: 'Enter your PC specs to test compatibility' };

  const minRaw = cleanSteamHtml(game.pc_requirements?.minimum || '').toLowerCase();
  const recRaw = cleanSteamHtml(game.pc_requirements?.recommended || '').toLowerCase();

  if (!minRaw && !recRaw) {
    return { status: 'unknown', reason: 'No PC requirement text available in game record' };
  }

  const reasons = [];
  let failsMin = false;
  let belowRec = false;

  // OS platform check
  const osKey = userPc.os; // 'windows' | 'mac' | 'linux'
  if (game.platforms && game.platforms[osKey] === false) {
    failsMin = true;
    reasons.push(`Not marked supported on ${osKey.toUpperCase()}`);
  }

  // Extract RAM in MB or GB from minimum text if present
  let reqRamMb = 0;
  const mbMatch = minRaw.match(/(\d+)\s*mb\s*ram/);
  const gbMatch = minRaw.match(/(\d+)\s*gb\s*ram/);
  if (mbMatch) reqRamMb = Number(mbMatch[1]);
  else if (gbMatch) reqRamMb = Number(gbMatch[1]) * 1024;

  const userRamMb = (Number(userPc.ramGb) || 0) * 1024;
  if (reqRamMb > 0 && userRamMb < reqRamMb) {
    failsMin = true;
    reasons.push(`RAM: Your ${userPc.ramGb} GB < Min ${(reqRamMb / 1024).toFixed(1)} GB`);
  }

  // Extract Storage in GB from minimum text if present
  const storageMatch = minRaw.match(/(\d+)\s*gb\s*(available\s*space|hard\s*drive|ssd|storage)/i);
  const reqStorageGb = storageMatch ? Number(storageMatch[1]) : 0;
  if (reqStorageGb > 0 && Number(userPc.freeStorageGb) < reqStorageGb) {
    failsMin = true;
    reasons.push(`Storage: ${userPc.freeStorageGb} GB free < Min ${reqStorageGb} GB`);
  }

  // Extract VRAM in MB from minimum text if present
  const vramMatch = minRaw.match(/(\d+)\s*mb\s*(video|vram|graphics)/i);
  const reqVramMb = vramMatch ? Number(vramMatch[1]) : 0;
  if (reqVramMb > 0 && Number(userPc.vramMb) < reqVramMb) {
    failsMin = true;
    reasons.push(`VRAM: ${userPc.vramMb} MB < Min ${reqVramMb} MB`);
  }

  // Check if user has recommended specs when present
  const recRamGbMatch = recRaw.match(/(\d+)\s*gb\s*ram/);
  const recRamMbMatch = recRaw.match(/(\d+)\s*mb\s*ram/);
  const recRamMb = recRamGbMatch
    ? Number(recRamGbMatch[1]) * 1024
    : recRamMbMatch
    ? Number(recRamMbMatch[1])
    : 0;

  if (!failsMin && recRamMb > 0 && userRamMb < recRamMb) {
    belowRec = true;
    reasons.push(`Meets Minimum, below Recommended RAM (${(recRamMb / 1024).toFixed(1)} GB)`);
  }

  if (failsMin) {
    return { status: 'fail', reason: reasons[0] || 'Below minimum requirements' };
  }
  if (belowRec) {
    return { status: 'warn', reason: reasons[0] || 'Playable on Minimum specs' };
  }
  return { status: 'pass', reason: 'Meets listed requirements' };
}
