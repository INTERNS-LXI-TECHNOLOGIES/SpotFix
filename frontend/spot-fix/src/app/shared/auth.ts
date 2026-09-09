export const TOKEN_KEY = "spotfix_access_token";

export function getToken() {
  if (typeof window === "undefined") return null;
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY);
}

export function isLoggedIn() {
  return Boolean(getToken());
}

export function apiBaseUrl() {
  return process.env.NEXT_PUBLIC_API_URL || "http://localhost:8081";
}

export function googleOAuthUrl() {
  return `${apiBaseUrl()}/oauth2/authorization/google`;
}
