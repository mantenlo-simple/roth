import { defineConfig } from 'vite';
import { resolve } from 'path';
import { cpSync } from 'fs';

// Custom plugin to copy HugeRTE's standalone UMD files into dist/
function copyHugeRTE() {
  return {
    name: 'copy-hugerte',
    closeBundle() {
      const srcDir = resolve(__dirname, 'node_modules/hugerte');
      const outDir = resolve(__dirname, 'dist');

      // Copy core script as hugerte.js to match your Java template
      cpSync(resolve(srcDir, 'hugerte.min.js'), resolve(outDir, 'hugerte.js'));

      // Copy required UI folders (skins, themes, icons, plugins)
      for (const folder of ['skins', 'themes', 'icons', 'plugins', 'models']) {
        try {
          cpSync(resolve(srcDir, folder), resolve(outDir, folder), { recursive: true });
        } catch {
          // Ignore if an optional folder isn't present
        }
      }
    }
  };
}

export default defineConfig({
  // Use a relative base so built assets are referenced relative to the
  // location of the loaded `main.js`. At runtime the page will load
  // `main.js` from `${portalRoot}/assets/main.js`, so relative asset
  // URLs will resolve under the correct context automatically.
  base: './',

  // Prevent Vite's dev server (esbuild) from converting hugerte into a frozen ESM namespace  
  optimizeDeps: {
    exclude: ['hugerte']
  },

  plugins: [copyHugeRTE()],
  
  build: {
    // Enable CSS code splitting so each chunk gets its own CSS file
    cssCodeSplit: true,
    // Disable asset hashing so names stay predictable for Java
    rollupOptions: {
      input: {
        main: './index.html'
      },
	  external: ['hugerte'],
      output: {
        // Use 'main' for the entry point instead of 'index'
        entryFileNames: 'main.js',
        chunkFileNames: '[name].js',
        assetFileNames: '[name].[ext]',
		globals: {
		  hugerte: 'hugerte'
		},
		// Split dependencies into separate files
        manualChunks: {
          'chartjs': ['chart.js'],
          'codemirror': ['codemirror']//,
          //'suneditor': ['suneditor'],
		 // 'hugerte': ['hugerte']
        }
      }
    }
  }
});
