export type Lang = 'bn' | 'en';

export function fmtNumber(value: number | null | undefined, lang: Lang): string {
  if (value === null || value === undefined || !Number.isFinite(Number(value))) return '';
  return Number(value).toLocaleString(lang === 'bn' ? 'bn-BD' : 'en-US');
}

export function fmtDate(value: string | null | undefined, lang: Lang): string {
  if (!value) return '';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleDateString(lang === 'bn' ? 'bn-BD' : 'en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function fmtBytes(bytes: number, lang: Lang): string {
  if (!Number.isFinite(bytes)) return '';
  if (bytes < 1024) return `${fmtNumber(bytes, lang)} B`;
  if (bytes < 1024 * 1024) return `${fmtNumber(Math.round(bytes / 102.4) / 10, lang)} KB`;
  return `${fmtNumber(Math.round(bytes / 104857.6) / 10, lang)} MB`;
}

/** Only http/https links are rendered as anchors (user content safety). */
export function safeUrl(url: string | null | undefined): string | null {
  if (!url) return null;
  try {
    const parsed = new URL(url);
    return parsed.protocol === 'http:' || parsed.protocol === 'https:' ? url : null;
  } catch {
    return null;
  }
}
