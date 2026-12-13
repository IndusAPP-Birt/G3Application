import { ResponseError } from './generated';

export async function collectPages(fetchPage) {
  const entries = [];
  let page = 0;
  let totalPages;
  do {
    const { data } = await fetchPage(page);
    entries.push(...data.content);
    totalPages = data.totalPages;
    page++;
  } while (page < totalPages);
  return entries;
}

export async function lookupPage(request) {
  try {
    const { data: item, ...metadata } = await request;
    return { ...metadata, data: { content: [item], page: 0, totalPages: 1 } };
  } catch (error) {
    if (error instanceof ResponseError && error.response.status === 404) {
      return { data: { content: [], page: 0, totalPages: 0 } };
    }
    throw error;
  }
}

