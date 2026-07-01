
package com.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;

import org.graalvm.webimage.api.JS;
import org.graalvm.webimage.api.JSNumber;
import org.graalvm.webimage.api.JSObject;

public class NodeMain {
    private static final String RESULT_PREFIX = "__JAVAC_RESULT__:";

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println(RESULT_PREFIX + "error:no-input");
            return;
        }

        Path firstParent = Path.of(args[0]).toAbsolutePath().getParent();

        List<JavacCompilerWrapper.FileContent> inputs = new ArrayList<>();
        for (String filePath : args) {
            String source = readFile(filePath);
            String name = Path.of(filePath).getFileName().toString();
            inputs.add(new JavacCompilerWrapper.FileContent(name, source.getBytes(StandardCharsets.UTF_8)));
        }

        JavacCompilerWrapper.Result r = JavacCompilerWrapper.compileFiles(
                        List.of("-Xlint:all"),
                        inputs.toArray(new JavacCompilerWrapper.FileContent[0]));

        for (Diagnostic<? extends JavaFileObject> d : r.diagnostics()) {
            System.err.println(d);
        }

        if (!r.success()) {
            System.err.println(RESULT_PREFIX + "error");
            return;
        }

        StringBuilder names = new StringBuilder();
        for (JavacCompilerWrapper.FileContent f : r.files()) {
            Path outputPath = (firstParent == null) ? Path.of(f.name()) : firstParent.resolve(f.name());
            byte[] bytecode = f.content();

            
            JSObject byteArray = JSObject.create();
            byteArray.set("length", JSNumber.of(bytecode.length));
            for (int i = 0; i < bytecode.length; i++) {
                byteArray.set(i, JSNumber.of(bytecode[i]));
            }
            writeFile(outputPath.toString(), byteArray);

            if (names.length() > 0) {
                names.append(',');
            }
            names.append(f.name());
        }

        System.err.println(RESULT_PREFIX + "ok:" + names);
    }

    @JS.Coerce
    @JS("""
                    const fs = require("fs");
                    return fs.readFileSync(path, {encoding: "utf-8"});
                    """)
    private static native String readFile(String path);

    @JS.Coerce
    @JS("""
                    const fs = require("fs");
                    const nodePath = require("node:path");
                    const { Buffer } = require("node:buffer");
                    fs.mkdirSync(nodePath.dirname(path), { recursive: true });
                    fs.writeFileSync(path, Buffer.from(content));
                    """)
    private static native void writeFile(String path, JSObject content);
}
