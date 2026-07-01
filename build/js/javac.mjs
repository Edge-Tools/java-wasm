
















import { createRequire } from 'node:module';
import { fileURLToPath } from 'node:url';
import * as nodePath from 'node:path';
import * as fs from 'node:fs';
import * as os from 'node:os';

const require = createRequire(import.meta.url);
const here = nodePath.dirname(fileURLToPath(import.meta.url));
const LAUNCHER = nodePath.join(here, 'javac.js');
const WASM = nodePath.join(here, 'javac.js.wasm');
const RESULT_PREFIX = '__JAVAC_RESULT__:';

export default async function Module(opts = {}) {
  const print = opts.print || ((s) => process.stdout.write(String(s) + '\n'));
  const printErr = opts.printErr || ((s) => process.stderr.write(String(s) + '\n'));

  const workDir = opts.workDir || fs.mkdtempSync(nodePath.join(os.tmpdir(), 'javac-wasm-'));

  const FS = {
    writeFile(name, data) {
      const p = nodePath.join(workDir, name);
      fs.mkdirSync(nodePath.dirname(p), { recursive: true });
      fs.writeFileSync(p, typeof data === 'string' ? data : Buffer.from(data));
      return p;
    },
    readFile(name) {
      return fs.readFileSync(nodePath.join(workDir, name));
    },
    exists(name) {
      return fs.existsSync(nodePath.join(workDir, name));
    },
    readdir(sub = '.') {
      return fs.readdirSync(nodePath.join(workDir, sub));
    },
    path(name) {
      return nodePath.join(workDir, name);
    },
    workDir,
  };

  let lastResult = null;

  
  
  async function callMain(args = []) {
    const resolved = args.map((a) => {
      if (typeof a === 'string' && !nodePath.isAbsolute(a) && fs.existsSync(nodePath.join(workDir, a))) {
        return nodePath.join(workDir, a);
      }
      return a;
    });

    let status = null; 
    let classFiles = [];

    const origLog = console.log;
    const origErr = console.error;
    console.log = (...a) => print(a.map(String).join(' '));
    console.error = (...a) => {
      const line = a.map(String).join(' ');
      if (line.startsWith(RESULT_PREFIX)) {
        const rest = line.slice(RESULT_PREFIX.length);
        if (rest.startsWith('ok')) {
          status = 'ok';
          const i = rest.indexOf(':');
          const names = i >= 0 ? rest.slice(i + 1) : '';
          classFiles = names ? names.split(',').filter(Boolean) : [];
        } else {
          status = 'error';
        }
        return; 
      }
      printErr(line);
    };

    
    delete require.cache[require.resolve(LAUNCHER)];
    let code = 0;
    try {
      const GraalVM = require(LAUNCHER);
      if (!GraalVM || typeof GraalVM.run !== 'function') {
        throw new Error('javac.js did not export GraalVM.run (launcher patch missing)');
      }
      const config = new GraalVM.Config();
      config.wasm_path = WASM;
      await GraalVM.run(resolved, config);
    } catch (e) {
      code = 1;
      printErr(String((e && e.stack) || e));
    } finally {
      console.log = origLog;
      console.error = origErr;
    }

    if (status === 'error' && code === 0) code = 1;
    lastResult = { success: status === 'ok', classFiles, code };
    return code;
  }

  return {
    callMain,
    FS,
    get result() {
      return lastResult;
    },
  };
}
