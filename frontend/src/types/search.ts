export type CategoryTab = 'all' | 'ai' | 'images' | 'news' | 'videos' | 'shopping' | 'code' | 'academic';

export interface SearchResult {
  id: string;
  title: string;
  url: string;
  displayUrl: string;
  snippet?: string;
  highlightedSnippet?: string;
  favicon?: string;
  publishedDate?: string;
  category: CategoryTab;
  // Category specific fields
  image?: {
    thumbnail: string;
    original: string;
    width: number;
    height: number;
    aspectRatio?: string;
  };
  news?: {
    publisher: string;
    publisherLogo?: string;
    timeAgo: string;
    breaking?: boolean;
  };
  video?: {
    thumbnail: string;
    duration: string;
    channel: string;
    views: string;
    youtubeId?: string;
  };
  code?: {
    language: string;
    codeSnippet: string;
    repoName?: string;
    stars?: number;
  };
  academic?: {
    authors: string[];
    journal?: string;
    year: number;
    citations: number;
    pdfUrl?: string;
  };
  tags?: string[];
}

export interface AutoCompleteItem {
  id: string;
  query: string;
  type: 'trending' | 'history' | 'suggestion';
  category?: string;
}

export interface KnowledgeGraphEntity {
  id: string;
  title: string;
  subtitle: string;
  description: string;
  imageUrl?: string;
  attributes: { label: string; value: string }[];
  relatedTopics: string[];
  officialUrl?: string;
  wikipediaUrl?: string;
}

export interface AIOverview {
  summary: string;
  keyPoints: string[];
  sources: { title: string; url: string; snippet: string }[];
  suggestedFollowUps: string[];
  generatedByAI?: boolean;
}

export interface SearchFilters {
  dateRange: 'any' | 'past24h' | 'pastWeek' | 'pastMonth' | 'pastYear';
  safeSearch: boolean;
  region: string;
  language: string;
  exactMatch?: boolean;
}

export interface SearchHistoryItem {
  id: string;
  query: string;
  timestamp: string; // ISO string
  category: CategoryTab;
  resultsCount: number;
}

export interface SearchResponse {
  query: string;
  queryLogId?: number | null;
  totalResults: number;
  searchTimeSeconds: number;
  currentPage: number;
  totalPages: number;
  resultsPerPage: number;
  results: SearchResult[];
  knowledgeGraph?: KnowledgeGraphEntity;
  aiOverview?: AIOverview;
  spellingCorrection?: string;
  relatedSearches: string[];
}

export interface AppSettings {
  resultsPerPage: number;
  language: string;
  safeSearch: boolean;
  dateRange: SearchFilters['dateRange'];
  aiOverviewAutoExpand: boolean;
  openLinksInNewTab: boolean;
}
