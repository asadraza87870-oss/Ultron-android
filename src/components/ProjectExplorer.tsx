import { useEffect, useMemo, useState } from 'react';
import { Check, Copy, Download, Search } from 'lucide-react';
import { PROJECT_FILES, ProjectFile, downloadAndroidProjectZip } from '../utils/projectFiles';

interface ProjectExplorerProps {
  initialFileQuery?: string;
}

const CATEGORIES = ['all', 'github', 'gradle', 'resources', 'core', 'ui', 'audio & live', 'vision & creator', 'tools', 'data & prompt', 'tests'];

export function ProjectExplorer({ initialFileQuery = '' }: ProjectExplorerProps) {
  const [search, setSearch] = useState(initialFileQuery);
  const [category, setCategory] = useState('all');
  const [selectedPath, setSelectedPath] = useState<string>(
    () => PROJECT_FILES[0]?.path ?? ''
  );
  const [copied, setCopied] = useState(false);
  const [downloading, setDownloading] = useState(false);

  useEffect(() => {
    if (initialFileQuery) {
      setSearch(initialFileQuery);
      setCategory('all');
      const match = PROJECT_FILES.find((f) =>
        f.path.toLowerCase().includes(initialFileQuery.toLowerCase())
      );
      if (match) setSelectedPath(match.path);
    }
  }, [initialFileQuery]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return PROJECT_FILES.filter((f) => {
      const catOk = category === 'all' || f.category === category;
      const qOk = !q || f.path.toLowerCase().includes(q);
      return catOk && qOk;
    });
  }, [search, category]);

  const activeFile: ProjectFile | undefined =
    PROJECT_FILES.find((f) => f.path === selectedPath) ?? filtered[0] ?? PROJECT_FILES[0];

  const totalLines = useMemo(
    () => PROJECT_FILES.reduce((sum, f) => sum + f.lines, 0),
    []
  );

  const handleCopy = async () => {
    if (!activeFile) return;
    await navigator.clipboard.writeText(activeFile.content);
    setCopied(true);
    setTimeout(() => setCopied(false), 1600);
  };

  const handleDownload = async () => {
    setDownloading(true);
    try {
      await downloadAndroidProjectZip();
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4 border-b border-[#d9d9d9] pb-4 dark:border-[#262626]">
        <div>
          <p className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
            android studio project tree
          </p>
          <h2 className="mt-1 text-2xl font-light tracking-tight text-black dark:text-white">
            com.ultron.assistant
          </h2>
          <p className="mt-1 font-mono text-xs tabular-nums text-[#808080]">
            {PROJECT_FILES.length} files · {totalLines.toLocaleString()} lines · minSdk 33 · targetSdk 36 · zero offline model bloat
          </p>
        </div>

        <button
          type="button"
          onClick={handleDownload}
          disabled={downloading}
          className="flex cursor-pointer items-center gap-2 whitespace-nowrap border border-black bg-black px-5 py-2.5 font-mono text-[11px] tracking-[1.8px] text-white transition-opacity hover:opacity-80 disabled:opacity-50 dark:border-white dark:bg-white dark:text-black"
        >
          <Download className="h-3.5 w-3.5" />
          {downloading ? 'packing zip...' : 'download zip'}
        </button>
      </div>

      {/* Filter strip */}
      <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex flex-wrap items-center gap-1">
          {CATEGORIES.map((cat) => (
            <button
              key={cat}
              type="button"
              onClick={() => setCategory(cat)}
              className={`cursor-pointer whitespace-nowrap px-2.5 py-1.5 font-mono text-[10px] tracking-[1.5px] transition-colors ${
                category === cat
                  ? 'border border-black text-black dark:border-white dark:text-white'
                  : 'border border-transparent text-[#808080] hover:text-black dark:hover:text-white'
              }`}
            >
              {cat}
            </button>
          ))}
        </div>

        <div className="relative w-full lg:w-72">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#808080]" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="filter file path..."
            className="w-full border border-[#d9d9d9] bg-transparent py-2 pl-9 pr-3 font-mono text-xs text-black outline-none placeholder:text-[#808080] focus:border-black dark:border-[#262626] dark:text-white dark:focus:border-white"
          />
        </div>
      </div>

      {/* Explorer Split */}
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
        <div className="max-h-[640px] overflow-y-auto border border-[#d9d9d9] dark:border-[#262626] lg:col-span-4">
          {filtered.length === 0 ? (
            <p className="p-4 font-mono text-xs text-[#808080]">no files match filter.</p>
          ) : (
            <ul className="divide-y divide-[#d9d9d9] dark:divide-[#262626]">
              {filtered.map((file) => {
                const isSelected = activeFile?.path === file.path;
                const shortName = file.path.split('/').pop() ?? file.path;
                const dirPath = file.path.slice(0, Math.max(0, file.path.length - shortName.length - 1));
                return (
                  <li key={file.path}>
                    <button
                      type="button"
                      onClick={() => setSelectedPath(file.path)}
                      className={`flex w-full cursor-pointer items-center justify-between gap-3 px-4 py-3 text-left transition-colors ${
                        isSelected
                          ? 'bg-black text-white dark:bg-white dark:text-black'
                          : 'text-black hover:bg-black/5 dark:text-white dark:hover:bg-white/5'
                      }`}
                    >
                      <div className="min-w-0">
                        <div className="truncate font-mono text-xs">{shortName}</div>
                        {dirPath && (
                          <div
                            className={`truncate font-mono text-[10px] ${
                              isSelected ? 'text-[#808080]' : 'text-[#808080]'
                            }`}
                          >
                            {dirPath}
                          </div>
                        )}
                      </div>
                      <span className="shrink-0 font-mono text-[10px] tabular-nums text-[#808080]">
                        {file.lines}L
                      </span>
                    </button>
                  </li>
                );
              })}
            </ul>
          )}
        </div>

        <div className="min-w-0 border border-[#d9d9d9] dark:border-[#262626] lg:col-span-8">
          {activeFile ? (
            <>
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#d9d9d9] px-4 py-3 dark:border-[#262626]">
                <div className="min-w-0">
                  <p className="truncate font-mono text-xs text-black dark:text-white">
                    {activeFile.path}
                  </p>
                  <p className="font-mono text-[10px] tabular-nums text-[#808080]">
                    {activeFile.lines} lines · {(activeFile.bytes / 1024).toFixed(1)} kb · {activeFile.category}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={handleCopy}
                  className="flex cursor-pointer items-center gap-1.5 whitespace-nowrap border border-[#d9d9d9] px-3 py-1.5 font-mono text-[10px] tracking-[1.5px] text-black hover:border-black dark:border-[#262626] dark:text-white dark:hover:border-white"
                >
                  {copied ? <Check className="h-3 w-3" /> : <Copy className="h-3 w-3" />}
                  {copied ? 'copied' : 'copy file'}
                </button>
              </div>
              <pre className="max-h-[580px] overflow-auto p-4 font-mono text-[12px] leading-relaxed text-black dark:text-white">
                <code>{activeFile.content}</code>
              </pre>
            </>
          ) : (
            <p className="p-6 font-mono text-xs text-[#808080]">select a file to inspect.</p>
          )}
        </div>
      </div>
    </div>
  );
}
