package org.example.docs.service;

import java.nio.file.Path;

@FunctionalInterface
public interface PdfRenderer {

    void render(Path output);
}
