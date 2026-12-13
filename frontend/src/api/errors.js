import { ResponseError } from './generated';

export async function apiErrorMessage(error, fallback) {
  const response = error instanceof ResponseError
    ? await error.response.json().catch(() => null)
    : null;
  const fieldErrors = Object.values(response?.errors ?? {}).flat();
  return fieldErrors.length > 0 ? fieldErrors.join(' ') : response?.message ?? fallback;
}
