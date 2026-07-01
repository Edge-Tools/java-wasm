
package com.example.preload;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class PreLoadedPackage {

        public final String packageName;

        private final Map<String, PreLoadedPackage> subPackages = new HashMap<>();

        private final Map<String, byte[]> fileContents = new HashMap<>();

    public PreLoadedPackage(String packageName) {
        this.packageName = packageName;
    }

        public PreLoadedPackage get(String subPackageName) {
        return subPackages.computeIfAbsent(subPackageName, PreLoadedPackage::new);
    }

    public void add(String fileName, byte[] readAllBytes) {
        fileContents.put(fileName, readAllBytes);
    }

        public void fillFileSystem(Path basePath) throws IOException {
        Path packagePath = basePath.resolve(packageName);
        for (Map.Entry<String, byte[]> entry : fileContents.entrySet()) {
            Path filePath = packagePath.resolve(entry.getKey());
            Path parent = filePath.getParent();
            assert parent != null;
            Files.createDirectories(parent);
            Files.createFile(filePath);
            Files.write(filePath, entry.getValue());
        }
        for (PreLoadedPackage subPackage : subPackages.values()) {
            subPackage.fillFileSystem(packagePath);
        }
    }
}
