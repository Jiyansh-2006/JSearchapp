import React, { useEffect, useMemo, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowUpRight, Compass, Search, Sparkles, TrendingUp } from 'lucide-react';
import { Logo } from '../components/search/Logo';
import { SearchBar } from '../components/search/SearchBar';
import { SEOHead } from '../components/layout/SEOHead';
import { useSearch } from '../context/SearchContext';
import { TRENDING_SEARCHES } from '../utils/mockData';

type Particle = { x: number; y: number; ox: number; oy: number; vx: number; vy: number; r: number; hue: number; z: number };

const ParticleField: React.FC = () => {
  const canvasRef = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    const ctx = canvas?.getContext('2d');
    if (!canvas || !ctx) return;
    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    let width = 0;
    let height = 0;
    let frame = 0;
    let particles: Particle[] = [];
    const pointer = { x: 0, y: 0, active: false };

    const resize = () => {
      const bounds = canvas.getBoundingClientRect();
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      width = bounds.width;
      height = bounds.height;
      if (!pointer.active) {
        pointer.x = width / 2;
        pointer.y = height / 2;
      }
      canvas.width = Math.round(width * dpr);
      canvas.height = Math.round(height * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      const count = Math.min(260, Math.floor((width * height) / 5000));
      particles = Array.from({ length: count }, () => {
        const x = Math.random() * width;
        const y = Math.random() * height;
        return { x, y, ox: x, oy: y, vx: 0, vy: 0, r: 1.1 + Math.random() * 1.5, hue: [212, 224, 238, 258, 345][Math.floor(Math.random() * 5)], z: 0.25 + Math.random() * 0.75 };
      });
    };

    const move = (event: PointerEvent) => {
      const rect = canvas.getBoundingClientRect();
      if (
        event.clientX < rect.left ||
        event.clientX > rect.right ||
        event.clientY < rect.top ||
        event.clientY > rect.bottom
      ) {
        pointer.active = false;
        return;
      }
      pointer.x = event.clientX - rect.left;
      pointer.y = event.clientY - rect.top;
      pointer.active = true;
    };
    const clearPointer = () => { pointer.active = false; };
    const draw = () => {
      ctx.clearRect(0, 0, width, height);
      for (const dot of particles) {
        const depth = 0.55 + dot.z * 0.8;
        const x = dot.x + (pointer.active ? pointer.x - width / 2 : 0) * (dot.z - 0.5) * 0.045;
        const y = dot.y + (pointer.active ? pointer.y - height / 2 : 0) * (dot.z - 0.5) * 0.045;
        const dx = x - (pointer.active ? pointer.x : -1000);
        const dy = y - (pointer.active ? pointer.y : -1000);
        const distance = Math.hypot(dx, dy);
        if (!reducedMotion && pointer.active && distance < 155 && distance > 0) {
          const force = (155 - distance) / 155;
          dot.vx += (dx / distance) * force * 1.3 * (0.6 + dot.z);
          dot.vy += (dy / distance) * force * 1.3 * (0.6 + dot.z);
        }
        dot.vx += (dot.ox - dot.x) * 0.012;
        dot.vy += (dot.oy - dot.y) * 0.012;
        dot.vx *= 0.91;
        dot.vy *= 0.91;
        dot.x += dot.vx;
        dot.y += dot.vy;
        ctx.beginPath();
        ctx.fillStyle = `hsla(${dot.hue}, 76%, 55%, ${0.32 + dot.z * 0.4})`;
        ctx.arc(x, y, dot.r * depth, 0, Math.PI * 2);
        ctx.fill();
      }
      const grid = new Map<string, number[]>();
      particles.forEach((dot, index) => {
        const key = `${Math.floor(dot.x / 62)}:${Math.floor(dot.y / 62)}`;
        const cell = grid.get(key);
        if (cell) cell.push(index);
        else grid.set(key, [index]);
      });
      for (let i = 0; i < particles.length; i += 1) {
        const dot = particles[i];
        const cellX = Math.floor(dot.x / 62);
        const cellY = Math.floor(dot.y / 62);
        for (let x = cellX - 1; x <= cellX + 1; x += 1) {
          for (let y = cellY - 1; y <= cellY + 1; y += 1) {
            for (const j of grid.get(`${x}:${y}`) || []) {
              if (j <= i) continue;
              const neighbor = particles[j];
              const distance = Math.hypot(dot.x - neighbor.x, dot.y - neighbor.y);
              if (distance < 62) {
                ctx.beginPath();
                ctx.strokeStyle = `rgba(99,102,241,${(1 - distance / 62) * 0.16 * Math.min(dot.z, neighbor.z)})`;
                ctx.lineWidth = 0.7;
                ctx.moveTo(dot.x, dot.y);
                ctx.lineTo(neighbor.x, neighbor.y);
                ctx.stroke();
              }
            }
          }
        }
      }
      if (!reducedMotion) frame = requestAnimationFrame(draw);
    };

    resize();
    draw();
    window.addEventListener('resize', resize);
    window.addEventListener('pointermove', move);
    window.addEventListener('pointerleave', clearPointer);
    window.addEventListener('blur', clearPointer);
    return () => {
      cancelAnimationFrame(frame);
      window.removeEventListener('resize', resize);
      window.removeEventListener('pointermove', move);
      window.removeEventListener('pointerleave', clearPointer);
      window.removeEventListener('blur', clearPointer);
    };
  }, []);

  return <canvas ref={canvasRef} aria-hidden="true" className="jsearch-particles pointer-events-auto absolute inset-0 h-full w-full" />;
};

export const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const { executeSearch, setCategory, clearSearch } = useSearch();
  const websiteStructuredData = useMemo(() => {
    const origin = window.location.origin;
    return {
      '@context': 'https://schema.org',
      '@type': 'WebSite',
      name: 'JSearch',
      url: origin,
      description: 'Search web pages, images, news, videos, music platforms, shopping links, and academic research.',
      potentialAction: { '@type': 'SearchAction', target: `${origin}/search?q={search_term_string}`, 'query-input': 'required name=search_term_string' },
    };
  }, []);

  const handleSearch = async (query: string) => {
    const cleanQuery = query.trim();
    if (!cleanQuery) return;
    setCategory('all');
    await executeSearch(cleanQuery, 1, 'all');
    navigate(`/search?q=${encodeURIComponent(cleanQuery)}&category=all`);
  };

  return (
    <main className="relative isolate flex min-h-[calc(100vh-8rem)] flex-col items-center overflow-hidden px-5 pb-20 pt-16 sm:pt-24">
      <SEOHead title="JSearch — A clearer way to search" description="Search web pages, images, news, videos, shopping links, and research from one place." path="/" structuredData={websiteStructuredData} />
      <div className="pointer-events-none absolute inset-x-0 top-0 -z-10 h-[620px] opacity-80 [mask-image:linear-gradient(to_bottom,black,transparent)]">
        <ParticleField />
      </div>

      <section className="relative z-10 flex w-full max-w-3xl flex-col items-center text-center">
        <Logo size="xl" showTagline={false} />
        <h1 className="mt-6 max-w-2xl text-balance text-4xl font-semibold tracking-[-0.045em] text-slate-950 sm:text-6xl dark:text-white">
          Search the web, <span className="text-slate-500 dark:text-slate-400">your way.</span>
        </h1>
        <p className="mt-4 max-w-xl text-pretty text-sm leading-6 text-slate-600 sm:text-base dark:text-slate-400">
          One search for useful pages, ideas, and answers. Start anywhere.
        </p>

        <div className="mt-9 w-full max-w-2xl">
          <SearchBar variant="large" onSearch={handleSearch} autoFocus={true} />
        </div>

        <div className="mt-5 flex flex-wrap items-center justify-center gap-x-2 gap-y-2 text-sm text-slate-500 dark:text-slate-400">
          <span className="mr-1 inline-flex items-center gap-1.5 text-xs font-medium uppercase tracking-[0.12em] text-slate-400 dark:text-slate-500"><TrendingUp className="h-3.5 w-3.5" /> Try</span>
          {TRENDING_SEARCHES.slice(0, 5).map((item) => (
            <button key={item.id} onClick={() => handleSearch(item.query)} className="rounded-full border border-slate-200/80 bg-white/70 px-3 py-1.5 text-xs font-medium text-slate-600 transition-colors hover:border-slate-400 hover:text-slate-950 dark:border-white/10 dark:bg-white/[0.035] dark:text-slate-300 dark:hover:border-white/25 dark:hover:text-white">
              {item.query}
            </button>
          ))}
        </div>
      </section>

      <section className="relative z-10 mt-20 grid w-full max-w-5xl gap-3 sm:grid-cols-3" aria-label="Search features">
        {[
          { title: 'A broader view', body: 'Web, images, news, video, and research results together.', icon: Compass },
          { title: 'Useful context', body: 'Get a quick overview with links to the original sources.', icon: Search },
          { title: 'Your preferences', body: 'Choose the appearance and search settings that suit you.', icon: ArrowUpRight },
        ].map(({ title, body, icon: Icon }, index) => (
          <article key={title} className="group rounded-2xl border border-slate-200/80 bg-white/65 p-5 shadow-[0_1px_2px_rgba(15,23,42,0.03)] backdrop-blur-sm transition-colors duration-200 hover:border-slate-300 hover:bg-white dark:border-white/[0.09] dark:bg-white/[0.025] dark:hover:border-white/15 dark:hover:bg-white/[0.045]">
            <div className="mb-6 flex items-center justify-between">
              <span className="text-[11px] font-medium tracking-[0.14em] text-slate-400 dark:text-slate-500">0{index + 1}</span>
              <Icon className="h-4 w-4 text-slate-400 transition-colors group-hover:text-slate-700 dark:text-slate-500 dark:group-hover:text-slate-200" />
            </div>
            <h2 className="text-sm font-semibold text-slate-900 dark:text-slate-100">{title}</h2>
            <p className="mt-1.5 text-sm leading-5 text-slate-500 dark:text-slate-400">{body}</p>
          </article>
        ))}
      </section>

      <button
        type="button"
        onClick={() => { clearSearch(); setCategory('ai'); navigate('/search?category=ai'); }}
        className="relative z-10 mt-7 inline-flex items-center gap-2 rounded-full border border-slate-200 bg-white/70 px-4 py-2 text-sm font-medium text-slate-700 shadow-sm transition hover:border-indigo-300 hover:text-indigo-700 dark:border-white/10 dark:bg-white/[0.035] dark:text-slate-300 dark:hover:border-indigo-400/40 dark:hover:text-indigo-200"
      >
        <Sparkles className="h-4 w-4 text-indigo-500 dark:text-indigo-300" /> Ask JSearch AI anything
      </button>
    </main>
  );
};
