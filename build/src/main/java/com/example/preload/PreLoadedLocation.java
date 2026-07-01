
package com.example.preload;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PreLoadedLocation {

        public final PreLoadedPackage emptyPackage = new PreLoadedPackage("");

    /**
     * Stores the file contents in the correct {@link PreLoadedPackage} under {@link #emptyPackage}.
     *
     * @param packageName Name of package
     * @param fileName Name of file in package
     * @param readAllBytes File contents
     */
    public void put(String packageName, String fileName, byte[] readAllBytes) {
        String[] packages = packageName.split("\\.");
        PreLoadedPackage targetPackage = emptyPackage;
        for (String subPackage : packages) {
            
            targetPackage = targetPackage.get(subPackage);
        }
        targetPackage.add(fileName, readAllBytes);
    }

        public void fillFileSystem(Path basePath) throws IOException {
        Files.createDirectories(basePath);
        emptyPackage.fillFileSystem(basePath);
    }
}
