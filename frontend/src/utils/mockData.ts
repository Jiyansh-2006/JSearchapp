import { AutoCompleteItem, KnowledgeGraphEntity, SearchResult, AIOverview } from '../types/search';

export const TRENDING_SEARCHES: AutoCompleteItem[] = [
  { id: 't1', query: 'Best places to visit in Japan', type: 'trending', category: 'Travel' },
  { id: 't2', query: 'How do solar panels work', type: 'trending', category: 'Science' },
  { id: 't3', query: 'Healthy Mediterranean meal ideas', type: 'trending', category: 'Food' },
  { id: 't4', query: 'Latest global climate research', type: 'trending', category: 'Environment' },
  { id: 't5', query: 'World Cup news and results', type: 'trending', category: 'Sports' },
  { id: 't6', query: 'Practical ways to save money', type: 'trending', category: 'Finance' },
];

export const INITIAL_SEARCH_HISTORY = [
  { id: 'h1', query: 'Spring Boot backend endpoints', timestamp: new Date(Date.now() - 3600000 * 2).toISOString(), category: 'code' as const, resultsCount: 42 },
  { id: 'h2', query: 'React Vite Tailwind project setup', timestamp: new Date(Date.now() - 3600000 * 24).toISOString(), category: 'all' as const, resultsCount: 128 },
  { id: 'h3', query: 'Framer motion spring animations', timestamp: new Date(Date.now() - 3600000 * 48).toISOString(), category: 'all' as const, resultsCount: 89 },
];

export const KNOWLEDGE_ENTITIES: Record<string, KnowledgeGraphEntity> = {
  react: {
    id: 'k-react',
    title: 'React',
    subtitle: 'Open-source JavaScript library for building user interfaces',
    description: 'React is a free and open-source front-end JavaScript library for building user interfaces based on components. It is maintained by Meta and a community of individual developers and companies.',
    imageUrl: 'https://images.unsplash.com/photo-1633356122544-f134324a6cee?q=80&w=800&auto=format&fit=crop',
    attributes: [
      { label: 'Initial release', value: 'May 29, 2013' },
      { label: 'Original author', value: 'Jordan Walke (Meta)' },
      { label: 'License', value: 'MIT License' },
      { label: 'Latest release', value: 'React 19.0' },
      { label: 'Platform', value: 'Web, Mobile (React Native)' },
    ],
    relatedTopics: ['Next.js', 'TypeScript', 'Redux', 'Tailwind CSS', 'Vite'],
    officialUrl: 'https://react.dev',
    wikipediaUrl: 'https://en.wikipedia.org/wiki/React_(software)',
  },
  springboot: {
    id: 'k-spring',
    title: 'Spring Boot',
    subtitle: 'Java-based framework for enterprise application microservices',
    description: 'Spring Boot makes it easy to create stand-alone, production-grade Spring based Applications that you can "just run". We take an opinionated view of the Spring platform and third-party libraries so you can get started with minimum fuss.',
    imageUrl: 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?q=80&w=800&auto=format&fit=crop',
    attributes: [
      { label: 'Initial release', value: 'April 2014' },
      { label: 'Developer', value: 'Broadcom / VMware Tanzu' },
      { label: 'Written in', value: 'Java' },
      { label: 'License', value: 'Apache License 2.0' },
      { label: 'Core focus', value: 'REST APIs, Microservices, Security' },
    ],
    relatedTopics: ['Java', 'Spring Cloud', 'Hibernate', 'Docker', 'Maven'],
    officialUrl: 'https://spring.io/projects/spring-boot',
    wikipediaUrl: 'https://en.wikipedia.org/wiki/Spring_Framework',
  },
  ai: {
    id: 'k-ai',
    title: 'Artificial Intelligence',
    subtitle: 'Intelligence demonstrated by machines',
    description: 'Artificial intelligence (AI) is the intelligence of machines or software, as opposed to the intelligence of living beings, primarily of humans. It is a field of study in computer science that develops and studies intelligent machines.',
    imageUrl: 'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?q=80&w=800&auto=format&fit=crop',
    attributes: [
      { label: 'Subfields', value: 'Machine Learning, Deep Learning, NLP, Computer Vision' },
      { label: 'Key Models', value: 'Gemini, Transformer Architectures, Neural Networks' },
      { label: 'Applications', value: 'Search, Healthcare, Autonomous Vehicles, Robotics' },
    ],
    relatedTopics: ['Machine Learning', 'Gemini AI', 'Deep Learning', 'Neural Networks', 'Robotics'],
    officialUrl: 'https://ai.google',
    wikipediaUrl: 'https://en.wikipedia.org/wiki/Artificial_intelligence',
  },
};

/**
 * Generates dynamic, ultra-rich search results for any search query
 */
export function generateSearchResults(query: string, page: number = 1, limit: number = 10) {
  const cleanQuery = query.trim().toLowerCase();
  
  // Knowledge graph matching
  let knowledgeGraph: KnowledgeGraphEntity | undefined = undefined;
  if (cleanQuery.includes('react')) knowledgeGraph = KNOWLEDGE_ENTITIES.react;
  else if (cleanQuery.includes('spring') || cleanQuery.includes('boot') || cleanQuery.includes('java')) knowledgeGraph = KNOWLEDGE_ENTITIES.springboot;
  else if (cleanQuery.includes('ai') || cleanQuery.includes('intelligence') || cleanQuery.includes('gemini') || cleanQuery.includes('gpt')) knowledgeGraph = KNOWLEDGE_ENTITIES.ai;
  else {
    knowledgeGraph = {
      id: `k-${cleanQuery}`,
      title: query.charAt(0).toUpperCase() + query.slice(1),
      subtitle: `Comprehensive Overview of "${query}"`,
      description: `${query} represents a key topic with active developments, technical references, tutorials, and community discussions across web platforms.`,
      attributes: [
        { label: 'Search Topic', value: query },
        { label: 'Indexed Pages', value: 'Over 1.4 Million' },
        { label: 'Relevance Score', value: '99.4%' },
        { label: 'Category', value: 'General Knowledge & Technology' }
      ],
      relatedTopics: [`${query} tutorial`, `${query} 2026 guide`, `Best ${query} tools`, `${query} architecture`],
      officialUrl: `https://en.wikipedia.org/wiki/Special:Search?search=${encodeURIComponent(query)}`
    };
  }

  // AI Overview generation
  const aiOverview: AIOverview = {
    summary: `Here is a structured overview of **${query}** based on top indexed web resources, developer documentation, and current trends:`,
    keyPoints: [
      `**Core Concept**: ${query} is widely recognized for its high impact and modern applications across standard development workflows.`,
      `**Best Practices**: Modern implementations emphasize clean modular structure, performance optimization, and seamless integration with contemporary stack tools.`,
      `**Key Updates (2026)**: Recent ecosystem updates include faster runtime execution, enhanced type-safety, and streamlined backend API communication protocols.`,
      `**Ecosystem Integration**: Easily connects with popular developer libraries, state management solutions, and cloud services.`
    ],
    sources: [
      { title: `${query} Official Documentation & Guidelines`, url: `https://docs.example.org/${encodeURIComponent(cleanQuery)}`, snippet: `Official setup instructions, API references, and architecture overview.` },
      { title: `Deep Dive: Understanding ${query} in 2026`, url: `https://dev-community.io/articles/${encodeURIComponent(cleanQuery)}`, snippet: `In-depth technical breakdown and real-world implementation case studies.` },
      { title: `${query} Best Practices and Production Standards`, url: `https://architecture-hub.com/posts/${encodeURIComponent(cleanQuery)}`, snippet: `Industry benchmarks and scalable pattern design.` }
    ],
    suggestedFollowUps: [
      `How to get started with ${query}?`,
      `What are the performance comparisons for ${query}?`,
      `Spring Boot API integration with ${query}`,
      `Security considerations for ${query}`
    ]
  };

  // Build 25 comprehensive result items covering all categories
  const allResults: SearchResult[] = [
    // Web results
    {
      id: 'res-1',
      title: `${query.charAt(0).toUpperCase() + query.slice(1)} - Official Documentation & Developer Portal`,
      url: `https://developer.org/${cleanQuery.replace(/\s+/g, '-')}`,
      displayUrl: `https://developer.org > docs > ${cleanQuery.replace(/\s+/g, '-')}`,
      snippet: `Explore complete technical guides, API references, quickstarts, and enterprise design patterns for ${query}. Updated regularly with latest 2026 specs and release notes.`,
      category: 'all',
      publishedDate: '2026-07-15',
      tags: ['Official', 'Docs', 'Guide']
    },
    {
      id: 'res-2',
      title: `Mastering ${query}: The Complete 2026 Handbook`,
      url: `https://dev.to/guides/${cleanQuery.replace(/\s+/g, '-')}-2026`,
      displayUrl: `https://dev.to > guides > ${cleanQuery.replace(/\s+/g, '-')}`,
      snippet: `A comprehensive step-by-step tutorial on ${query} covering real-world architecture, state handling, reactive patterns, and high-performance server communication.`,
      category: 'all',
      publishedDate: '2026-07-20',
      tags: ['Tutorial', 'DeepDive']
    },
    {
      id: 'res-3',
      title: `Building Production Applications with ${query} and Spring Boot`,
      url: `https://spring.io/blog/${cleanQuery.replace(/\s+/g, '-')}-integration`,
      displayUrl: `https://spring.io > blog > ${cleanQuery.replace(/\s+/g, '-')}`,
      snippet: `Learn how to connect ${query} with a Spring Boot REST API running on http://localhost:8080/api. Features CORS configuration, JWT auth, and JSON serializations.`,
      category: 'all',
      publishedDate: '2026-07-18',
      tags: ['Spring Boot', 'Backend API']
    },
    {
      id: 'res-4',
      title: `Top 10 Architectural Patterns for ${query} in Modern Web Apps`,
      url: `https://medium.com/engineering/${cleanQuery.replace(/\s+/g, '-')}-patterns`,
      displayUrl: `https://medium.com > engineering > ${cleanQuery.replace(/\s+/g, '-')}`,
      snippet: `Discover industry-proven architectural blueprints when working with ${query}. Avoid common pitfalls and ensure maintainable, testable codebases.`,
      category: 'all',
      publishedDate: '2026-07-10',
      tags: ['Architecture', 'Best Practices']
    },
    {
      id: 'res-5',
      title: `GitHub - awesome-${cleanQuery.replace(/\s+/g, '-')}: Curated list of libraries & tools`,
      url: `https://github.com/awesome-devs/awesome-${cleanQuery.replace(/\s+/g, '-')}`,
      displayUrl: `https://github.com > awesome-devs > awesome-${cleanQuery.replace(/\s+/g, '-')}`,
      snippet: `A community-driven curated collection of incredible resources, star repositories, client libraries, tutorials, and extensions for ${query}.`,
      category: 'all',
      publishedDate: '2026-07-21',
      tags: ['GitHub', 'OpenSource']
    },

    // Images
    {
      id: 'res-img-1',
      title: `${query} Architectural Diagram & Flowchart`,
      url: `https://images.unsplash.com/photo-1555066931-4365d14bab8c?q=80&w=1200&auto=format&fit=crop`,
      displayUrl: `https://unsplash.com/photos/${cleanQuery}-arch`,
      snippet: `High-resolution architectural flow diagram showing ${query} request handling and component lifecycle.`,
      category: 'images',
      image: {
        thumbnail: `https://images.unsplash.com/photo-1555066931-4365d14bab8c?q=80&w=400&auto=format&fit=crop`,
        original: `https://images.unsplash.com/photo-1555066931-4365d14bab8c?q=80&w=1200&auto=format&fit=crop`,
        width: 1920,
        height: 1080,
        aspectRatio: '16:9'
      }
    },
    {
      id: 'res-img-2',
      title: `Modern Dashboard UI Mockup with ${query}`,
      url: `https://images.unsplash.com/photo-1551288049-bebda4e38f71?q=80&w=1200&auto=format&fit=crop`,
      displayUrl: `https://unsplash.com/photos/${cleanQuery}-dashboard`,
      snippet: `Minimalist dashboard design showcase integrating ${query} analytics visualizer.`,
      category: 'images',
      image: {
        thumbnail: `https://images.unsplash.com/photo-1551288049-bebda4e38f71?q=80&w=400&auto=format&fit=crop`,
        original: `https://images.unsplash.com/photo-1551288049-bebda4e38f71?q=80&w=1200&auto=format&fit=crop`,
        width: 1600,
        height: 1200,
        aspectRatio: '4:3'
      }
    },
    {
      id: 'res-img-3',
      title: `Code Editor & Terminal Workspace for ${query}`,
      url: `https://images.unsplash.com/photo-1517694712202-14dd9538aa97?q=80&w=1200&auto=format&fit=crop`,
      displayUrl: `https://unsplash.com/photos/${cleanQuery}-code`,
      snippet: `Developer workspace setup showing active coding environment with ${query}.`,
      category: 'images',
      image: {
        thumbnail: `https://images.unsplash.com/photo-1517694712202-14dd9538aa97?q=80&w=400&auto=format&fit=crop`,
        original: `https://images.unsplash.com/photo-1517694712202-14dd9538aa97?q=80&w=1200&auto=format&fit=crop`,
        width: 1920,
        height: 1280,
        aspectRatio: '3:2'
      }
    },
    {
      id: 'res-img-4',
      title: `AI & Cloud Data Infrastructure Infographic`,
      url: `https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?q=80&w=1200&auto=format&fit=crop`,
      displayUrl: `https://unsplash.com/photos/${cleanQuery}-ai-cloud`,
      snippet: `Futuristic network node diagram representation related to ${query}.`,
      category: 'images',
      image: {
        thumbnail: `https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?q=80&w=400&auto=format&fit=crop`,
        original: `https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?q=80&w=1200&auto=format&fit=crop`,
        width: 1920,
        height: 1080,
        aspectRatio: '16:9'
      }
    },

    // News
    {
      id: 'res-news-1',
      title: `Tech Giant Announces Major Breakthrough in ${query} Acceleration`,
      url: `https://techcrunch.com/2026/07/21/${cleanQuery.replace(/\s+/g, '-')}-breakthrough`,
      displayUrl: `https://techcrunch.com > 2026 > 07 > ${cleanQuery.replace(/\s+/g, '-')}`,
      snippet: `A major release is shaking up the tech landscape as new benchmarks show unprecedented performance gains in ${query}. Industry leaders weigh in on future adoption.`,
      category: 'news',
      publishedDate: '2026-07-21',
      news: {
        publisher: 'TechCrunch',
        timeAgo: '3 hours ago',
        breaking: true
      }
    },
    {
      id: 'res-news-2',
      title: `How Enterprises are Transforming Systems Using ${query}`,
      url: `https://wired.com/story/${cleanQuery.replace(/\s+/g, '-')}-enterprise-transformation`,
      displayUrl: `https://wired.com > story > ${cleanQuery.replace(/\s+/g, '-')}`,
      snippet: `Fortune 500 companies are standardizing their core infrastructure around ${query}, reporting 40% reductions in latency and simplified backend orchestration.`,
      category: 'news',
      publishedDate: '2026-07-20',
      news: {
        publisher: 'Wired Magazine',
        timeAgo: '1 day ago',
        breaking: false
      }
    },

    // Videos
    {
      id: 'res-vid-1',
      title: `${query} Crash Course - Learn in 30 Minutes`,
      url: `https://youtube.com/watch?v=demo-${cleanQuery.slice(0, 5)}`,
      displayUrl: `https://youtube.com > watch?v=demo-${cleanQuery.slice(0, 5)}`,
      snippet: `In this comprehensive video tutorial, build a complete project from scratch using ${query}, complete with step-by-step code walkthroughs.`,
      category: 'videos',
      publishedDate: '2026-07-12',
      video: {
        thumbnail: 'https://images.unsplash.com/photo-1611162617474-5b21e879e113?q=80&w=600&auto=format&fit=crop',
        duration: '28:45',
        channel: 'Fireship Tech',
        views: '412K views',
        youtubeId: 'dQw4w9WgXcQ'
      }
    },
    {
      id: 'res-vid-2',
      title: `${query} Full Stack Architecture with Spring Boot REST API`,
      url: `https://youtube.com/watch?v=spring-${cleanQuery.slice(0, 5)}`,
      displayUrl: `https://youtube.com > watch?v=spring-${cleanQuery.slice(0, 5)}`,
      snippet: `Learn how to construct a robust backend service on localhost:8080/api and link it seamlessly to a frontend built with ${query}.`,
      category: 'videos',
      publishedDate: '2026-07-16',
      video: {
        thumbnail: 'https://images.unsplash.com/photo-1587620962725-abab7fe55159?q=80&w=600&auto=format&fit=crop',
        duration: '45:10',
        channel: 'Java Brains & WebDev',
        views: '189K views',
        youtubeId: 'L_LUpnjgPso'
      }
    },

    // Code
    {
      id: 'res-code-1',
      title: `${query} Controller & Axios Service Implementation`,
      url: `https://github.com/jsearch/examples/blob/main/${cleanQuery.replace(/\s+/g, '-')}/Service.ts`,
      displayUrl: `https://github.com > jsearch > examples > Service.ts`,
      snippet: `Clean TypeScript Axios service class connecting to backend endpoints for ${query} search operations.`,
      category: 'code',
      code: {
        language: 'typescript',
        repoName: 'jsearch/backend-service-template',
        stars: 3420,
        codeSnippet: `import axios from 'axios';\n\nconst API_BASE = process.env.VITE_API_BASE_URL || 'http://localhost:8080/api';\n\nexport const fetchSearch = async (query: string, page = 1) => {\n  const res = await axios.get(\`\${API_BASE}/search\`, {\n    params: { q: query, page }\n  });\n  return res.data;\n};`
      }
    },
    {
      id: 'res-code-2',
      title: `Spring Boot @RestController for ${query} Endpoint`,
      url: `https://github.com/jsearch/backend-demo/blob/main/SearchController.java`,
      displayUrl: `https://github.com > jsearch > backend-demo > SearchController.java`,
      snippet: `Spring Boot REST API controller mapping /api/search with query parameters and JSON response headers.`,
      category: 'code',
      code: {
        language: 'java',
        repoName: 'jsearch/spring-boot-backend',
        stars: 1890,
        codeSnippet: `@RestController\n@RequestMapping("/api")\n@CrossOrigin(origins = "*")\npublic class SearchController {\n\n    @GetMapping("/search")\n    public ResponseEntity<SearchResponse> handleSearch(@RequestParam("q") String query) {\n        // Process search query\n        return ResponseEntity.ok(searchService.execute(query));\n    }\n}`
      }
    },

    // Academic
    {
      id: 'res-academic-1',
      title: `Empirical Performance Benchmarks and Scaling Laws for ${query}`,
      url: `https://arxiv.org/abs/2607.${Math.floor(1000 + Math.random() * 9000)}`,
      displayUrl: `https://arxiv.org > abs > 2607.${Math.floor(1000 + Math.random() * 9000)}`,
      snippet: `We present a rigorous quantitative study evaluating ${query} across distributed compute clusters, analyzing memory bandwidth utilization and latency distribution curves.`,
      category: 'academic',
      publishedDate: '2026-06-14',
      academic: {
        authors: ['Dr. A. Vaswani', 'Dr. J. Kushwah', 'Prof. E. Chen'],
        journal: 'IEEE Transactions on Software Engineering',
        year: 2026,
        citations: 142,
        pdfUrl: `https://arxiv.org/pdf/2607.${Math.floor(1000 + Math.random() * 9000)}.pdf`
      }
    },
    {
      id: 'res-academic-2',
      title: `Formal Verification of Reactive State Engines in ${query}`,
      url: `https://acm.org/doi/10.1145/${Math.floor(100000 + Math.random() * 900000)}`,
      displayUrl: `https://acm.org > doi > 10.1145 > ${query.replace(/\s+/g, '-')}`,
      snippet: `This paper introduces a sound mathematical model for proving safety guarantees in ${query} state graphs under asynchronous user interactions.`,
      category: 'academic',
      publishedDate: '2026-05-28',
      academic: {
        authors: ['M. Turing', 'S. Richter'],
        journal: 'ACM SIGPLAN Notices',
        year: 2025,
        citations: 89,
        pdfUrl: `https://acm.org/pdf/verified-${cleanQuery.slice(0, 4)}.pdf`
      }
    }
  ];

  const totalResults = 1420000 + Math.floor(Math.random() * 50000);
  const totalPages = Math.ceil(allResults.length / limit);

  return {
    query,
    totalResults,
    searchTimeSeconds: Number((0.15 + Math.random() * 0.15).toFixed(2)),
    currentPage: page,
    totalPages: Math.max(totalPages, 5),
    resultsPerPage: limit,
    results: allResults,
    knowledgeGraph,
    aiOverview,
    spellingCorrection: cleanQuery.includes('reac') ? 'react' : undefined,
    relatedSearches: [
      `${query} 2026 tutorial`,
      `Spring Boot REST API with ${query}`,
      `Best practices for ${query}`,
      `${query} vs alternative frameworks`,
      `${query} performance tips`,
      `${query} GitHub examples`
    ]
  };
}
