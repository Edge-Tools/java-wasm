
package com.example;

import java.nio.file.Path;

public class PackageNamingUtil {

        public static String extractPackageName(Path fsPath) {
        if (fsPath.startsWith("META-INF")) {
            return "";
        } else {
            Path packagePath = fsPath.getParent();

            if (packagePath == null) {
                return "";
            }

            return packagePath.toString().replace('/', '.');
        }
    }

    public static String removeExtension(String fileName) {
        int suffixIdx = fileName.lastIndexOf('.');
        assert suffixIdx >= 0 : fileName;
        return fileName.substring(0, suffixIdx);
    }
}
