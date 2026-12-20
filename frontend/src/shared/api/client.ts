/**
 * Central HTTP client. ALL API calls go through the per-resource modules in
 * this folder (issues.ts, claims.ts, ...) which use this client.
 * Teammates: never call fetch() directly from a page — add a function to the
 * matching api module instead.
 */

const TOKEN_KEY = 'jonoshor_token';

export function getToken(): string | null {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch {
    return null;
  }
}

export function setToken(token: string | null): void {
  try {
    if (token) localStorage.setItem(TOKEN_KEY, token);
    else localStorage.removeItem(TOKEN_KEY);
  } catch {
    /* storage may be disabled */
  }
}

/** Backend error shape: { timestamp, status, error, message, path, fieldErrors? } */
export class ApiError extends Error {
  status: number;
  fieldErrors?: Record<string, string>;

  constructor(status: number, message: string, fieldErrors?: Record<string, string>) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function parseError(res: Response): Promise<ApiError> {
  let message = `Request failed (${res.status})`;
  let fieldErrors: Record<string, string> | undefined;
  try {
    const body = await res.json();
    if (body?.message) message = String(body.message);
    if (body?.fieldErrors && typeof body.fieldErrors === 'object') fieldErrors = body.fieldErrors;
  } catch {
    /* non-JSON error body */
  }
  return new ApiError(res.status, message, fieldErrors);
}

interface RequestOptions {
  method?: string;
  body?: unknown;
  formData?: FormData;
  /** Auth endpoints: a 401 there means bad credentials, not session expiry. */
  skipAuthRedirect?: boolean;
}

export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const headers: Record<string, string> = {};
  const token = getToken();
  if (token) headers['Authorization'] = `Bearer ${token}`;

  let body: BodyInit | undefined;
  if (options.formData) {
    body = options.formData; // browser sets multipart boundary
  } else if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json';
    body = JSON.stringify(options.body);
  }

  let res: Response;
  try {
    res = await fetch(`/api${path}`, { method: options.method ?? 'GET', headers, body });
  } catch {
    throw new ApiError(0, 'NETWORK_ERROR');
  }

  if (res.status === 401 && !options.skipAuthRedirect) {
    setToken(null);
    window.dispatchEvent(new CustomEvent('jonoshor:unauthorized'));
  }
  if (!res.ok) throw await parseError(res);
  if (res.status === 204) return undefined as T;
  return (await res.json()) as T;
}

export function queryString(params: Record<string, string | number | undefined | null>): string {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') search.set(key, String(value));
  });
  const qs = search.toString();
  return qs ? `?${qs}` : '';
}
