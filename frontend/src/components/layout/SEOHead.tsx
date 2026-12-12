import { useEffect } from 'react';

interface SEOHeadProps {
  title: string;
  description: string;
  path?: string;
  noIndex?: boolean;
  structuredData?: Record<string, unknown>;
}

function getSiteOrigin(): string {
  const configuredOrigin = import.meta.env.VITE_PUBLIC_SITE_URL?.trim();
  if (configuredOrigin) {
    try {
      const url = new URL(configuredOrigin);
      if (url.protocol === 'https:' || url.protocol === 'http:') {
        return url.origin;
      }
    } catch {
      console.warn('VITE_PUBLIC_SITE_URL must be an absolute HTTP(S) URL.');
    }
  }
  return window.location.origin;
}

function setMeta(
  attribute: 'name' | 'property',
  key: string,
  content: string
): void {
  let element = document.head.querySelector<HTMLMetaElement>(
    `meta[${attribute}="${key}"]`
  );
  if (!element) {
    element = document.createElement('meta');
    element.setAttribute(attribute, key);
    document.head.appendChild(element);
  }
  element.content = content;
}

export function SEOHead({
  title,
  description,
  path,
  noIndex = false,
  structuredData,
}: SEOHeadProps) {
  useEffect(() => {
    const origin = getSiteOrigin();
    const canonicalUrl = new URL(path || window.location.pathname, origin).href;
    const robots = noIndex
      ? 'noindex,nofollow'
      : 'index,follow,max-image-preview:large';

    document.title = title;
    setMeta('name', 'description', description);
    setMeta('name', 'robots', robots);
    setMeta('name', 'googlebot', robots);
    setMeta('property', 'og:title', title);
    setMeta('property', 'og:description', description);
    setMeta('property', 'og:type', 'website');
    setMeta('property', 'og:url', canonicalUrl);
    setMeta('property', 'og:site_name', 'JSearch');
    setMeta('name', 'twitter:card', 'summary');
    setMeta('name', 'twitter:title', title);
    setMeta('name', 'twitter:description', description);

    let canonical = document.head.querySelector<HTMLLinkElement>(
      'link[rel="canonical"]'
    );
    if (!canonical) {
      canonical = document.createElement('link');
      canonical.rel = 'canonical';
      document.head.appendChild(canonical);
    }
    canonical.href = canonicalUrl;

    document.getElementById('jsearch-structured-data')?.remove();
    if (structuredData) {
      const script = document.createElement('script');
      script.id = 'jsearch-structured-data';
      script.type = 'application/ld+json';
      script.textContent = JSON.stringify(structuredData);
      document.head.appendChild(script);
    }
  }, [title, description, path, noIndex, structuredData]);

  return null;
}
