package com.warpTech.collector.source;

import com.warpTech.collector.model.ScrapeSource;
import com.warpTech.collector.storage.SourceStorage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.io.IOException;

public class SourceManager {

    private final List<ScrapeSource> sources;
    private final SourceStorage sourceStorage;

    public SourceManager() {

        sourceStorage = new SourceStorage();

        List<ScrapeSource> loadedSources;

        try {
            loadedSources = sourceStorage.loadSources();
        } catch (IOException e) {
            System.err.println(
                    "Could not load saved sources: "
                            + e.getMessage()
            );

            loadedSources = new ArrayList<>();
        }

        sources = new ArrayList<>(loadedSources);
    }

    public void addSource(ScrapeSource source) {
        if (source != null) {
            sources.add(source);
            saveSources();
        }
    }

    public void updateSource(ScrapeSource oldSource, ScrapeSource newSource) {
       if (oldSource == null || newSource == null) {
           return;
       }

       int index = sources.indexOf(oldSource);
        if (index >= 0) {
            sources.set(index, newSource);
            saveSources();
        }
    }

    public void removeSource(ScrapeSource source) {
        if (sources.remove(source)) {
            saveSources();
        }
    }

    public List<ScrapeSource> getSources() {
        return Collections.unmodifiableList(sources);
    }

    public ScrapeSource findSourceByName(String name) {
        for (ScrapeSource source : sources) {
            if (source.getName().equalsIgnoreCase(name)) {
                return source;
            }
        }

        return null;
    }

    public boolean containsSource(String name) {
        return findSourceByName(name) != null;
    }

    public int getSourceCount() {
        return sources.size();
    }

    private void saveSources() {

        try {

            sourceStorage.saveSources(sources);

        } catch (IOException e) {

            System.err.println(
                    "Could not save sources: "
                            + e.getMessage()
            );
        }
    }
}
