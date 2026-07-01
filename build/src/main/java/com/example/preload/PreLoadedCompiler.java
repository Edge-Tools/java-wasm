
package com.example.preload;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class PreLoadedCompiler {
    private static final JavaCompiler c = ToolProvider.getSystemJavaCompiler();

    public static JavaCompiler getCompiler() {
        return c;
    }
}
