package com.automate.model;

public class LocatorDef {
    public String pageName;
    public String pageUrl;
    public String elementName;
    public String bestSelector;
    public String altSelectors;
    public double confidence;
    public String tag;
    public String lastVerified;

    public LocatorDef(String pageName, String pageUrl, String elementName,
                      String bestSelector, String altSelectors,
                      double confidence, String tag, String lastVerified) {
        this.pageName = pageName;
        this.pageUrl = pageUrl;
        this.elementName = elementName;
        this.bestSelector = bestSelector;
        this.altSelectors = altSelectors;
        this.confidence = confidence;
        this.tag = tag;
        this.lastVerified = lastVerified;
    }
}
