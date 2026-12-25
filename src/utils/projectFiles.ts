import JSZip from 'jszip';

export interface ProjectFile {
  path: string;
  content: string;
  lines: number;
  bytes: number;
  category: string;
  isBinary?: boolean;
  binaryUrl?: string;
}

const rawModules = import.meta.glob(
  [
    '../../android-project/**/*',
    '!../../android-project/**/*.jar',
    '../../android-project/.gitignore',
    '../../android-project/.github/workflows/*.yml',
  ],
  {
    query: '?raw',
    import: 'default',
    eager: true,
  }
) as Record<string, string>;

const binaryModules = import.meta.glob('../../android-project/**/*.jar', {
  query: '?url',
  import: 'default',
  eager: true,
}) as Record<string, string>;

function categorize(path: string): string {
  if (path.startsWith('.github/') || path === '.gitignore') return 'github';
  if (
    path.endsWith('.gradle.kts') ||
    path.endsWith('.properties') ||
    path.endsWith('.pro') ||
    path === 'gradlew' ||
    path === 'gradlew.bat' ||
    path.endsWith('.jar')
  ) {
    return 'gradle';
  }
  if (path.endsWith('.xml')) return 'resources';
  if (path.includes('/src/test/')) return 'tests';
  if (path.includes('/ui/')) return 'ui';
  if (path.includes('/audio/') || path.includes('/live/') || path.includes('/wake/')) return 'audio & live';
  if (path.includes('/vision/') || path.includes('/creator/') || path.includes('/overlay/') || path.includes('/service/')) return 'vision & creator';
  if (path.includes('/data/') || path.includes('/profile/')) return 'data & prompt';
  if (path.includes('/tools/')) return 'tools';
  return 'core';
}

const textFiles: ProjectFile[] = Object.entries(rawModules).map(([rawPath, content]) => {
  const cleaned = rawPath.replace(/^\.\.\/\.\.\//, '').replace(/^android-project\//, '');
  const text = typeof content === 'string' ? content : String(content);
  return {
    path: cleaned,
    content: text,
    lines: text.split('\n').length,
    bytes: text.length,
    category: categorize(cleaned),
  };
});

const jarFiles: ProjectFile[] = Object.entries(binaryModules).map(([rawPath, url]) => {
  const cleaned = rawPath.replace(/^\.\.\/\.\.\//, '').replace(/^android-project\//, '');
  return {
    path: cleaned,
    content:
      '# Binary file: official Gradle 8.11.1 wrapper JAR (43.6 KB).\n# Included automatically inside the downloaded ZIP archive with executable gradlew permissions.',
    lines: 2,
    bytes: 43583,
    category: categorize(cleaned),
    isBinary: true,
    binaryUrl: url,
  };
});

export const PROJECT_FILES: ProjectFile[] = [...textFiles, ...jarFiles].sort((a, b) =>
  a.path.localeCompare(b.path)
);

export async function downloadAndroidProjectZip(): Promise<void> {
  const zip = new JSZip();
  const root = zip.folder('Ultron-v3-Android');
  if (!root) return;

  for (const file of PROJECT_FILES) {
    if (file.isBinary && file.binaryUrl) {
      const response = await fetch(file.binaryUrl);
      const buffer = await response.arrayBuffer();
      root.file(file.path, buffer);
    } else if (file.path === 'gradlew') {
      root.file(file.path, file.content, { unixPermissions: '755' });
    } else {
      root.file(file.path, file.content);
    }
  }

  const blob = await zip.generateAsync({ type: 'blob', platform: 'UNIX' });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = 'Ultron-v3-Android-Project.zip';
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  URL.revokeObjectURL(url);
}
