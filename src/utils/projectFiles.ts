import JSZip from 'jszip';

export interface ProjectFile {
  path: string;
  content: string;
  lines: number;
  bytes: number;
  category: string;
}

const rawModules = import.meta.glob('../../android-project/**/*', {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

function categorize(path: string): string {
  if (path.endsWith('.gradle.kts') || path.endsWith('.properties') || path.endsWith('.pro')) return 'gradle';
  if (path.endsWith('.xml')) return 'resources';
  if (path.includes('/src/test/')) return 'tests';
  if (path.includes('/ui/')) return 'ui';
  if (path.includes('/audio/') || path.includes('/live/') || path.includes('/wake/')) return 'audio & live';
  if (path.includes('/vision/') || path.includes('/creator/') || path.includes('/overlay/') || path.includes('/service/')) return 'vision & creator';
  if (path.includes('/data/') || path.includes('/profile/')) return 'data & prompt';
  if (path.includes('/tools/')) return 'tools';
  return 'core';
}

export const PROJECT_FILES: ProjectFile[] = Object.entries(rawModules)
  .map(([rawPath, content]) => {
    const cleaned = rawPath.replace(/^\.\.\/\.\.\//, '').replace(/^android-project\//, '');
    const text = typeof content === 'string' ? content : String(content);
    return {
      path: cleaned,
      content: text,
      lines: text.split('\n').length,
      bytes: text.length,
      category: categorize(cleaned),
    };
  })
  .sort((a, b) => a.path.localeCompare(b.path));

export async function downloadAndroidProjectZip(): Promise<void> {
  const zip = new JSZip();
  const root = zip.folder('Ultron-v3-Android');
  if (!root) return;

  for (const file of PROJECT_FILES) {
    root.file(file.path, file.content);
  }

  const blob = await zip.generateAsync({ type: 'blob' });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = 'Ultron-v3-Android-Project.zip';
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  URL.revokeObjectURL(url);
}
