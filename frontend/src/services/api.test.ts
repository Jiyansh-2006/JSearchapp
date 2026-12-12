import assert from 'node:assert/strict';
import { afterEach, test } from 'node:test';

const storage = new Map<string, string>();
Object.defineProperty(globalThis, 'localStorage', {
  configurable: true,
  value: {
    getItem: (key: string) => storage.get(key) ?? null,
    setItem: (key: string, value: string) => storage.set(key, value),
    removeItem: (key: string) => storage.delete(key),
  },
});

const {
  apiClient,
  addSearchHistory,
  checkBackendHealth,
  clearAllSearchHistory,
  deleteSearchHistoryItem,
  fetchSearchHistory,
  fetchSearchResults,
} = await import('./api');
const { getMusicSearchLinks } = await import('../utils/topicSearchLinks');

const originalAdapter = apiClient.defaults.adapter;

afterEach(() => {
  apiClient.defaults.adapter = originalAdapter;
});

test('persists history and supports delete and clear actions', async () => {
  await clearAllSearchHistory();
  const saved = await addSearchHistory('persisted query', 'news', 4);

  assert.equal((await fetchSearchHistory())[0].id, saved.id);
  assert.ok(storage.has('jsearch_history'));
  assert.equal(await deleteSearchHistoryItem(saved.id), true);
  assert.deepEqual(await fetchSearchHistory(), []);

  await addSearchHistory('another query', 'all', 2);
  await clearAllSearchHistory();
  assert.deepEqual(JSON.parse(storage.get('jsearch_history') || 'null'), []);

  await addSearchHistory('shopping query', 'shopping', 3);
  assert.equal((await fetchSearchHistory())[0].category, 'shopping');
});

test('sends category and safe-search settings and preserves rich response data', async () => {
  let requestParams: Record<string, unknown> | undefined;

  apiClient.defaults.adapter = async (config) => {
    requestParams = config.params;
    return {
      data: {
        query: 'mars images',
        totalResults: 1,
        tookMs: 25,
        results: [{
          id: 'image-1',
          title: 'Mars surface',
          url: 'https://example.com/mars',
          displayUrl: 'example.com/mars',
          category: 'images',
          image: {
            thumbnail: 'https://example.com/thumb.jpg',
            original: 'https://example.com/image.jpg',
            width: 640,
            height: 480,
          },
        }],
        relatedSearches: ['mars rover'],
        aiOverview: {
          summary: 'Overview',
          keyPoints: ['Point'],
          sources: [],
          suggestedFollowUps: [],
        },
        knowledgeGraph: {
          id: 'mars',
          title: 'Mars',
          subtitle: 'Planet',
          description: 'The fourth planet from the Sun.',
          attributes: [],
          relatedTopics: [],
        },
      },
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
    };
  };

  const response = await fetchSearchResults(
    'mars images',
    1,
    10,
    'images',
    false
  );

  assert.deepEqual(requestParams, {
    q: 'mars images',
    page: 0,
    limit: 10,
    category: 'images',
    safeSearch: false,
    language: 'en',
    dateRange: 'any',
  });
  assert.equal(response.results[0].category, 'images');
  assert.equal(
    response.results[0].image?.original,
    'https://example.com/image.jpg'
  );
  assert.equal(response.aiOverview?.summary, 'Overview');
  assert.equal(response.knowledgeGraph?.title, 'Mars');
  assert.deepEqual(response.relatedSearches, ['mars rover']);
});

test('shares identical in-flight searches instead of sending duplicate requests', async () => {
  let requestCount = 0;
  apiClient.defaults.adapter = async (config) => {
    requestCount += 1;
    await new Promise((resolve) => setTimeout(resolve, 10));
    return {
      data: {
        query: 'quantum computing',
        totalResults: 1,
        tookMs: 20,
        results: [],
        relatedSearches: [],
      },
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
    };
  };

  const [first, second] = await Promise.all([
    fetchSearchResults('quantum computing'),
    fetchSearchResults('quantum computing'),
  ]);

  assert.equal(requestCount, 1);
  assert.equal(first, second);
});

test('rejects failed searches instead of disguising them as empty results', async () => {
  const originalConsoleError = console.error;
  console.error = () => undefined;
  apiClient.defaults.adapter = async () => {
    throw new Error('search service unavailable');
  };

  try {
    await assert.rejects(
      fetchSearchResults('request failure regression'),
      /search service unavailable/
    );
  } finally {
    console.error = originalConsoleError;
  }
});

test('reports search service offline when the health proxy is reachable', async () => {
  apiClient.defaults.adapter = async (config) => ({
    data: {
      status: 'ok',
      searchServiceConnected: false,
      searchServiceUrl: 'http://localhost:8081/api',
      liveWebSearchProviderConfigured: false,
      liveWebSearchProvider: 'DuckDuckGo + Bing RSS fallback',
    },
    status: 200,
    statusText: 'OK',
    headers: {},
    config,
  });

  const health = await checkBackendHealth();
  assert.equal(health.isConnected, false);
  assert.equal(health.message, 'Search service unavailable');
  assert.equal(health.liveWebSearchProviderConfigured, false);
  assert.equal(health.liveWebSearchProvider, 'DuckDuckGo + Bing RSS fallback');
});

test('offers music platform searches only when results indicate a music topic', () => {
  const songLinks = getMusicSearchLinks(
    'Perfect by Ed Sheeran overview',
    'Perfect (Ed Sheeran song)'
  );
  const unrelatedLinks = getMusicSearchLinks(
    'quantum computing',
    'A field of physics'
  );

  assert.deepEqual(songLinks.map(({ label }) => label), [
    'Search Spotify',
    'Search YouTube',
  ]);
  assert.ok(songLinks[0].url.includes('Perfect%20by%20Ed%20Sheeran'));
  assert.deepEqual(unrelatedLinks, []);
});
