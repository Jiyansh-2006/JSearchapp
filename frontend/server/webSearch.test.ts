import assert from 'node:assert/strict';
import { afterEach, test } from 'node:test';
import {
  fetchCategoryResults,
  buildAIOverview,
  fetchInternetSearch,
  fetchInternetNews,
  fetchWikipediaSearch,
  getPlatformSearchIntent,
  mergeSearchResults,
  paginateUnpagedSearchResults,
  rankRelevantSearchResults,
} from './webSearch.js';
import type { SearchResult } from '../src/types/search.js';

const originalFetch = globalThis.fetch;
const originalBraveApiKey = process.env.BRAVE_SEARCH_API_KEY;

afterEach(() => {
  globalThis.fetch = originalFetch;
  if (originalBraveApiKey === undefined) {
    delete process.env.BRAVE_SEARCH_API_KEY;
  } else {
    process.env.BRAVE_SEARCH_API_KEY = originalBraveApiKey;
  }
});

test('uses Brave web search and maps results without exposing the key in the URL', async () => {
  process.env.BRAVE_SEARCH_API_KEY = 'test-token';

  globalThis.fetch = async (input, init) => {
    const requestUrl = new URL(
      input instanceof Request ? input.url : String(input)
    );

    assert.equal(requestUrl.origin, 'https://api.search.brave.com');
    assert.equal(requestUrl.pathname, '/res/v1/web/search');
    assert.equal(requestUrl.searchParams.get('q'), 'post quantum TLS');
    assert.equal(requestUrl.searchParams.get('count'), '5');
    assert.equal(requestUrl.searchParams.get('offset'), '1');
    assert.equal(requestUrl.searchParams.get('text_decorations'), 'false');
    assert.equal(requestUrl.searchParams.get('search_lang'), 'fr');
    assert.equal(requestUrl.searchParams.get('freshness'), 'pw');
    assert.equal(requestUrl.searchParams.get('safesearch'), 'moderate');
    assert.equal(
      new Headers(init?.headers).get('X-Subscription-Token'),
      'test-token'
    );

    return new Response(
      JSON.stringify({
        query: { more_results_available: true },
        web: {
          results: [
            {
              title: 'Post-quantum TLS',
              url: 'https://example.com/pqc',
              description: 'A <strong>hybrid</strong> TLS overview.',
            },
            {
              title: 'Invalid URL',
              url: 'javascript:alert(1)',
              description: 'Must not be returned.',
            },
          ],
        },
      }),
      { status: 200, headers: { 'Content-Type': 'application/json' } }
    );
  };

  const page = await fetchInternetSearch(
    'post quantum TLS',
    5,
    1,
    true,
    'fr',
    'pastWeek'
  );

  assert.equal(page.hasProviderPagination, true);
  assert.equal(page.moreResultsAvailable, true);
  assert.equal(page.results.length, 1);
  assert.equal(page.results[0].title, 'Post-quantum TLS');
  assert.equal(page.results[0].url, 'https://example.com/pqc');
  assert.equal(page.results[0].snippet, 'A hybrid TLS overview.');
});

test('falls back to DuckDuckGo when no Brave key is configured', async () => {
  delete process.env.BRAVE_SEARCH_API_KEY;

  globalThis.fetch = async (input) => {
    const requestUrl = new URL(
      input instanceof Request ? input.url : String(input)
    );

    assert.equal(requestUrl.hostname, 'html.duckduckgo.com');
    assert.equal(requestUrl.searchParams.get('kp'), '1');
    return new Response(
      '<div class="result"><a class="result__a" href="https://example.com/">Fallback result</a><a class="result__snippet">Fallback snippet</a></div>',
      { status: 200 }
    );
  };

  const page = await fetchInternetSearch('fallback query', 5);

  assert.equal(page.hasProviderPagination, false);
  assert.equal(page.results.length, 1);
  assert.equal(page.results[0].title, 'Fallback result');
  assert.equal(page.moreResultsAvailable, false);
});

test('uses Bing RSS results when DuckDuckGo returns no web results', async () => {
  delete process.env.BRAVE_SEARCH_API_KEY;
  const requests: URL[] = [];

  globalThis.fetch = async (input) => {
    const url = new URL(input instanceof Request ? input.url : String(input));
    requests.push(url);

    if (url.hostname === 'html.duckduckgo.com') {
      return new Response('<html><body>No results</body></html>', {
        status: 200,
      });
    }

    assert.equal(url.hostname, 'www.bing.com');
    assert.equal(url.searchParams.get('q'), 'Spotify');
    assert.equal(url.searchParams.get('format'), 'rss');
    assert.equal(url.searchParams.get('adlt'), 'strict');
    return new Response(
      '<?xml version="1.0"?><rss><channel>' +
        '<item><title>Spotify &amp; Web Player</title>' +
        '<link>https://open.spotify.com/</link>' +
        '<description>Music &amp; podcasts</description></item>' +
        '<item><title>Spotify Download</title>' +
        '<link>https://www.spotify.com/download</link>' +
        '<description>Get Spotify for your devices.</description></item>' +
        '</channel></rss>',
      { status: 200, headers: { 'Content-Type': 'application/rss+xml' } }
    );
  };

  const page = await fetchInternetSearch('Spotify', 5);

  assert.equal(requests.length, 2);
  assert.equal(page.results.length, 2);
  assert.equal(page.results[0].title, 'Spotify & Web Player');
  assert.equal(page.results[0].url, 'https://open.spotify.com/');
  assert.equal(page.results[0].snippet, 'Music & podcasts');
  assert.equal(page.hasProviderPagination, false);
});

test('prioritizes live results, deduplicates URLs, and respects the result limit', () => {
  const result = (id: string, url: string): SearchResult => ({
    id,
    title: id,
    url,
    displayUrl: url,
    snippet: '',
    category: 'all',
  });

  const merged = mergeSearchResults(
    [
      result('live-first', 'https://example.com/page/'),
      result('live-second', 'https://example.org/page'),
    ],
    [
      result('local-duplicate', 'https://example.com/page'),
      result('local-third', 'https://example.net/page'),
    ],
    3
  );

  assert.deepEqual(
    merged.map(({ id }) => id),
    ['live-first', 'live-second', 'local-third']
  );
});

test('paginates fallback results without repeating URLs across pages', () => {
  const result = (id: string, url: string): SearchResult => ({
    id,
    title: id,
    url,
    displayUrl: url,
    snippet: '',
    category: 'all',
  });
  const primary = [
    result('platform-search', 'https://facebook.com/search'),
    result('live-one', 'https://example.com/one'),
    result('live-two', 'https://example.com/two'),
    result('live-three', 'https://example.com/three'),
  ];
  const supplemental = [
    result('wiki-one', 'https://example.org/one'),
    result('wiki-two', 'https://example.org/two'),
    result('wiki-three', 'https://example.org/three'),
    result('duplicate-live', 'https://example.com/one/'),
  ];

  const firstPage = paginateUnpagedSearchResults(
    primary,
    supplemental,
    0,
    4
  );
  const secondPage = paginateUnpagedSearchResults(
    primary,
    supplemental,
    1,
    4
  );

  assert.deepEqual(
    firstPage.results.map(({ id }) => id),
    ['platform-search', 'live-one', 'live-two', 'wiki-one']
  );
  assert.deepEqual(
    secondPage.results.map(({ id }) => id),
    ['live-three', 'wiki-two', 'wiki-three']
  );
  assert.equal(firstPage.totalResults, 7);
  assert.equal(secondPage.totalResults, 7);
});

test('filters unrelated results and ranks matches for multiword queries', () => {
  const result = (
    id: string,
    title: string,
    snippet: string
  ): SearchResult => ({
    id,
    title,
    url: `https://example.com/${id}`,
    displayUrl: 'example.com',
    snippet,
    category: 'all',
  });

  const ranked = rankRelevantSearchResults(
    'perfect by ed sheeran overview',
    [
      result('unrelated', 'Compiler - Wikipedia', 'An implementation of programming languages.'),
      result('artist-only', 'Macklemore and Ed Sheeran tour', 'A recent concert controversy.'),
      result('snippet-only', 'Macklemore tour', 'Ed Sheeran performs Perfect on tour.'),
      result('song', 'Perfect (Ed Sheeran song)', 'Overview of the romantic pop song.'),
    ]
  );

  assert.deepEqual(ranked.map(({ id }) => id), ['song']);
});

test('requires a title match so incidental snippet mentions are excluded', () => {
  const result = (
    id: string,
    title: string,
    snippet: string
  ): SearchResult => ({
    id,
    title,
    url: `https://example.com/${id}`,
    displayUrl: 'example.com',
    snippet,
    category: 'all',
  });

  const ranked = rankRelevantSearchResults(
    'best places to visit in Japan',
    [
      result('japan', 'Japan - Wikipedia', 'An island country in East Asia.'),
      result('book', "Oh, the Places You'll Go!", 'A title about opportunities and journeys.'),
      result('travel-guide', 'Best Places to Visit in Japan', 'Travel ideas for Japan.'),
    ]
  );

  assert.deepEqual(ranked.map(({ id }) => id), ['travel-guide']);
});

test('treats Facebook as a destination for a Doraemon search', () => {
  const intent = getPlatformSearchIntent('Doraemon cartoon on Facebook');
  assert.ok(intent);
  assert.equal(intent.topicQuery, 'Doraemon cartoon');
  assert.equal(
    new URL(intent.result.url).searchParams.get('q'),
    'Doraemon cartoon'
  );
  assert.equal(intent.result.title, 'Search Doraemon cartoon on Facebook');
  assert.ok(intent.result.tags?.includes('Platform search'));

  const ranked = rankRelevantSearchResults('Doraemon Facebook', [
    {
      id: 'doraemon-cartoon',
      title: 'Doraemon Cartoon Episodes',
      url: 'https://www.youtube.com/results?search_query=doraemon',
      displayUrl: 'youtube.com',
      snippet: 'Watch Doraemon cartoon episodes.',
      category: 'all',
    },
    {
      id: 'facebook-login',
      title: 'Facebook - Log in or Sign Up',
      url: 'https://www.facebook.com/',
      displayUrl: 'facebook.com',
      snippet: 'Connect with friends and the world around you.',
      category: 'all',
    },
  ]);

  assert.deepEqual(ranked.map(({ id }) => id), ['doraemon-cartoon']);
  assert.equal(getPlatformSearchIntent('Facebook'), undefined);
});

test('promotes and labels matching official homepages', () => {
  const ranked = rankRelevantSearchResults('OpenAI', [
    {
      id: 'wiki',
      title: 'OpenAI - Wikipedia',
      url: 'https://en.wikipedia.org/wiki/OpenAI',
      displayUrl: 'en.wikipedia.org',
      snippet: 'Artificial intelligence research company.',
      category: 'all',
    },
    {
      id: 'unverified-official',
      title: 'OpenAI Official Website',
      url: 'https://reviews.example/openai',
      displayUrl: 'reviews.example/openai',
      snippet: 'A third-party review site.',
      category: 'all',
    },
    {
      id: 'official',
      title: 'OpenAI',
      url: 'https://openai.com/',
      displayUrl: 'openai.com',
      snippet: 'Research and deployment company.',
      category: 'all',
    },
  ]);

  assert.equal(ranked[0].id, 'official');
  assert.ok(ranked[0].tags?.includes('Official website'));
  assert.ok(
    !ranked.find(({ id }) => id === 'unverified-official')?.tags?.includes('Official website')
  );
});

test('provides shopping marketplace search links without inventing products', async () => {
  const results = await fetchCategoryResults(
    'wireless headphones',
    'shopping',
    10
  );

  assert.equal(results.length, 3);
  assert.deepEqual(results.map(({ displayUrl }) => displayUrl), [
    'www.google.com/search',
    'www.amazon.com/s',
    'www.ebay.com/sch/i.html',
  ]);
  assert.ok(results.every(({ category }) => category === 'shopping'));
  assert.ok(results.every(({ snippet }) => snippet?.includes('Prices, stock')));
  assert.ok(results[0].url.includes('q=wireless%20headphones'));
});

test('uses Brave vertical search for image, news, and video results', async () => {
  process.env.BRAVE_SEARCH_API_KEY = 'test-token';

  const cases = [
    {
      category: 'images' as const,
      page: 1,
      response: {
        results: Array.from({ length: 4 }, (_, index) => ({
          title: `Image ${index + 1}`,
          url: `https://example.com/image-${index + 1}`,
          thumbnail: { src: `https://cdn.example.com/thumb-${index + 1}.jpg` },
          properties: {
            url: `https://cdn.example.com/image-${index + 1}.jpg`,
            width: 640,
            height: 480,
          },
        })),
      },
    },
    {
      category: 'news' as const,
      page: 1,
      response: {
        results: [{
          title: 'News result',
          url: 'https://example.com/news',
          description: 'A current report.',
          source: 'Example News',
          page_age: '2025-01-02T03:04:05Z',
        }],
      },
    },
    {
      category: 'videos' as const,
      page: 1,
      response: {
        results: [{
          title: 'Video result',
          url: 'https://www.youtube.com/watch?v=abcdefghijk',
          description: 'A video description.',
          publisher: 'Example Channel',
          duration: '3:12',
          views: '1K views',
          thumbnail: { src: 'https://cdn.example.com/video.jpg' },
        }],
      },
    },
  ];

  for (const testCase of cases) {
    globalThis.fetch = async (input, init) => {
      const requestUrl = new URL(
        input instanceof Request ? input.url : String(input)
      );
      assert.equal(
        requestUrl.pathname,
        `/res/v1/${testCase.category}/search`
      );
      assert.equal(requestUrl.searchParams.get('q'), 'sample query');
      assert.equal(requestUrl.searchParams.get('safesearch'), 'strict');
      assert.equal(requestUrl.searchParams.get('search_lang'), 'fr');
      assert.equal(requestUrl.searchParams.get('freshness'), 'pm');
      assert.equal(
        new Headers(init?.headers).get('X-Subscription-Token'),
        'test-token'
      );
      if (testCase.category === 'images') {
        assert.equal(requestUrl.searchParams.get('count'), '4');
        assert.equal(requestUrl.searchParams.has('offset'), false);
      } else {
        assert.equal(requestUrl.searchParams.get('offset'), '1');
      }

      return new Response(JSON.stringify(testCase.response), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    };

    const results = await fetchCategoryResults(
      'sample query',
      testCase.category,
      2,
      testCase.page,
      true,
      'fr',
      'pastMonth'
    );

    assert.equal(
      results.length,
      testCase.category === 'images' ? 2 : 1
    );
    assert.equal(results[0].category, testCase.category);
    if (testCase.category === 'images') {
      assert.equal(results[0].title, 'Image 3');
      assert.equal(
        results[0].image?.original,
        'https://cdn.example.com/image-3.jpg'
      );
    } else if (testCase.category === 'news') {
      assert.equal(results[0].news?.publisher, 'Example News');
    } else {
      assert.equal(results[0].video?.youtubeId, 'abcdefghijk');
    }
  }
});

test('applies locale and freshness to Google News fallback requests', async () => {
  delete process.env.BRAVE_SEARCH_API_KEY;

  globalThis.fetch = async (input) => {
    const requestUrl = new URL(
      input instanceof Request ? input.url : String(input)
    );

    if (requestUrl.hostname === 'news.google.com') {
      assert.equal(requestUrl.searchParams.get('q'), 'climate research when:7d');
      assert.equal(requestUrl.searchParams.get('hl'), 'fr-FR');
      assert.equal(requestUrl.searchParams.get('gl'), 'FR');
      assert.equal(requestUrl.searchParams.get('ceid'), 'FR:fr');
    } else {
      assert.equal(requestUrl.hostname, 'hn.algolia.com');
    }

    return new Response(
      requestUrl.hostname === 'news.google.com'
        ? '<rss><channel></channel></rss>'
        : JSON.stringify({ hits: [] }),
      {
        status: 200,
        headers: {
          'Content-Type': requestUrl.hostname === 'news.google.com'
            ? 'application/rss+xml'
            : 'application/json',
        },
      }
    );
  };

  assert.deepEqual(
    await fetchInternetNews('climate research', 5, 0, 'fr', 'pastWeek'),
    []
  );
});

test('builds a source-grounded overview for a category result without Gemini', async () => {
  const overview = await buildAIOverview(null, 'ocean conservation', [{
    id: 'news-1',
    title: 'Ocean conservation expands',
    url: 'https://example.com/ocean',
    displayUrl: 'example.com/ocean',
    snippet: 'Researchers report new marine protection areas.',
    category: 'news',
  }]);

  assert.ok(overview);
  assert.equal(overview.generatedByAI, false);
  assert.equal(overview.sources[0].title, 'Ocean conservation expands');
  assert.match(overview.summary, /marine protection areas/);
});

test('uses focused Wikipedia matches as relevant fallback web results', async () => {
  let requestCount = 0;
  globalThis.fetch = async (input) => {
    const requestUrl = new URL(
      input instanceof Request ? input.url : String(input)
    );

    requestCount += 1;
    if (requestUrl.pathname === '/w/api.php') {
      assert.equal(requestUrl.searchParams.get('srsearch'), 'perfect sheeran');
      return new Response(JSON.stringify({
        query: {
          search: [
            {
              title: 'Perfect (Ed Sheeran song)',
              snippet: '"Perfect" is a song by Ed Sheeran from his third studio album.',
            },
            {
              title: 'Macklemore–Ed Sheeran tour controversy',
              snippet: 'A controversy involving Ed Sheeran.',
            },
            {
              title: 'Compiler',
              snippet: 'A computer program that translates code.',
            },
          ],
        },
      }), { status: 200 });
    }

    throw new Error(`Unexpected Wikipedia request: ${requestUrl.pathname}`);
  };

  const search = await fetchWikipediaSearch(
    'perfect by ed sheeran overview',
    10
  );

  assert.equal(search.results[0].title, 'Perfect (Ed Sheeran song) - Wikipedia');
  assert.equal(search.results.length, 1);
  assert.equal(search.knowledgeGraph?.title, 'Perfect (Ed Sheeran song)');
  assert.equal(requestCount, 1);
  assert.match(search.knowledgeGraph?.description || '', /song by Ed Sheeran/);
});
