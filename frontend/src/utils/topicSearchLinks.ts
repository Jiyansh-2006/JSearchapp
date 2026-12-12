export interface TopicSearchLink {
  label: string;
  url: string;
}

export function getMusicSearchLinks(
  query: string,
  context = ''
): TopicSearchLink[] {
  const cleanQuery = query.trim();
  if (!cleanQuery) return [];

  const musicContext = `${cleanQuery} ${context}`;
  if (!/\b(song|music|lyrics|album|artist|singer|soundtrack|single|track|band)\b/i.test(musicContext)) {
    return [];
  }

  const encodedQuery = encodeURIComponent(cleanQuery);
  return [
    {
      label: 'Search Spotify',
      url: `https://open.spotify.com/search/${encodedQuery}`,
    },
    {
      label: 'Search YouTube',
      url: `https://www.youtube.com/results?search_query=${encodedQuery}`,
    },
  ];
}
