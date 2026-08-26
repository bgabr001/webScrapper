package com.warpTech.collector.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.warpTech.collector.model.ScrapeSource;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class SourceStorage {

    private static final Path STORAGE_FILE =
            Paths.get(System.getProperty("user.home"),
                    ".warptech-collector",
                    "sources.json");

    private final Gson gson;

    public SourceStorage() {
        gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    public void saveSources(List<ScrapeSource> sources) throws IOException {

        Path parentDirectory = STORAGE_FILE.getParent();

        if (parentDirectory != null) {
            Files.createDirectories(parentDirectory);
        }

        try (Writer writer = Files.newBufferedWriter(STORAGE_FILE)) {
            gson.toJson(sources, writer);
        }
    }

    public List<ScrapeSource> loadSources() throws IOException {

        if (!Files.exists(STORAGE_FILE)) {
            return new ArrayList<>();
        }

        try (Reader reader = Files.newBufferedReader(STORAGE_FILE)) {

            Type sourceListType =
                    new TypeToken<List<ScrapeSource>>() {
                    }.getType();

            List<ScrapeSource> sources =
                    gson.fromJson(reader, sourceListType);

            if (sources == null) {
                return new ArrayList<>();
            }

            return sources;
        }
    }
}