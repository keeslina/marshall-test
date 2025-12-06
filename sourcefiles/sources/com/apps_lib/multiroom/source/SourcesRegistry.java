package com.apps_lib.multiroom.source;

import java.util.ArrayList;
import java.util.List;

public class SourcesRegistry {
    private static SourcesRegistry mInstance;
    private int FIRST_PAGE;
    private int LOOPS = 1000;
    private int PAGE_COUNT;
    private final List<SourceEntry> listOfSources = new ArrayList();

    public static void init() {
        mInstance = new SourcesRegistry();
    }

    public static SourcesRegistry getInstance() {
        return mInstance;
    }

    private SourcesRegistry() {
    }

    public final void register(SourceTab tab, int resourceID) {
        this.listOfSources.add(new SourceEntry(tab, resourceID, this.listOfSources.size()));
    }

    public final void register(SourceTab tab, String text) {
        this.listOfSources.add(new SourceEntry(tab, text, this.listOfSources.size()));
    }

    public final void defineCarouselSize() {
        this.PAGE_COUNT = this.listOfSources.size();
        this.FIRST_PAGE = (this.PAGE_COUNT * this.LOOPS) / 2;
    }

    public final int getResourceIdBasedOnVirtualPosition(int virtualPosition) {
        return this.listOfSources.get(virtualPosition).mResourceID;
    }

    public final SourceTab getSourceTabBasedOnVirtualPosition(int virtualPosition) {
        return this.listOfSources.get(virtualPosition).mTab;
    }

    public final String getTextBasedOnVirtualPosition(int virtualPosition) {
        return this.listOfSources.get(virtualPosition).mText;
    }

    public final int getFirstPage() {
        return this.FIRST_PAGE;
    }

    public final int getPageCount() {
        return this.PAGE_COUNT;
    }

    public final int getTotalPageNumbers() {
        return this.PAGE_COUNT * this.LOOPS;
    }

    public final int getVirtualPosition(int realPosition) {
        return realPosition % this.PAGE_COUNT;
    }

    private class SourceEntry {
        int mIndex;
        int mResourceID;
        SourceTab mTab;
        String mText;

        SourceEntry(SourceTab tab, int resourceID, int index) {
            this.mTab = tab;
            this.mResourceID = resourceID;
            this.mIndex = index;
            this.mText = null;
        }

        SourceEntry(SourceTab tab, String text, int index) {
            this.mTab = tab;
            this.mResourceID = -1;
            this.mIndex = index;
            this.mText = text;
        }
    }
}
