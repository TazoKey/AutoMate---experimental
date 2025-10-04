package com.automate.scanner;

import com.automate.db.LocatorDatabase;
import com.automate.model.LocatorDef;
import com.google.gson.Gson;
import com.microsoft.playwright.*;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.*;

public class AutoMateLocatorScanner {
    private final LocatorDatabase db;
    private final Gson gson = new Gson();

    public AutoMateLocatorScanner(String dbPath) {
        this.db = new LocatorDatabase(dbPath);
    }

    public void scanPage(String pageName, String url) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            page.navigate(url);
            System.out.println("Scanning: " + url);

            // Execute JS inside page to get all relevant elements
            String jsScript = """
                Array.from(document.querySelectorAll('input, button, a, textarea, select, [role=button]')).map(el => ({
                    tag: el.tagName.toLowerCase(),
                    id: el.id || null,
                    name: el.name || null,
                    type: el.type || null,
                    text: el.innerText?.trim() || '',
                    placeholder: el.placeholder || '',
                    ariaLabel: el.getAttribute('aria-label') || '',
                    role: el.getAttribute('role') || ''
                }));
            """;

            List<Map<String, Object>> elements = (List<Map<String, Object>>) page.evaluate(jsScript);

            for (Map<String, Object> el : elements) {
                String tag = (String) el.get("tag");
                String id = (String) el.get("id");
                String name = (String) el.get("name");
                String placeholder = (String) el.get("placeholder");
                String text = (String) el.get("text");
                String aria = (String) el.get("ariaLabel");

                String elementName = inferElementName(el);
                String bestSelector = chooseBestSelector(id, name, text, placeholder, aria, tag);
                double confidence = calculateConfidence(id, name, text, aria, placeholder);
                String altSelectors = gson.toJson(altSelectors(id, name, text, placeholder, aria, tag));

                LocatorDef def = new LocatorDef(
                        pageName,
                        url,
                        elementName,
                        bestSelector,
                        altSelectors,
                        confidence,
                        tag,
                        LocalDateTime.now().toString()
                );
                saveLocator(def);
            }

            System.out.println("✅ Scan complete for page: " + pageName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String inferElementName(Map<String, Object> el) {
        String text = (String) el.get("text");
        String placeholder = (String) el.get("placeholder");
        String name = (String) el.get("name");
        if (text != null && !text.isEmpty()) return text;
        if (placeholder != null && !placeholder.isEmpty()) return placeholder;
        if (name != null && !name.isEmpty()) return name;
        return el.get("tag") + "_element";
    }

    private String chooseBestSelector(String id, String name, String text, String placeholder, String aria, String tag) {
        if (id != null && !id.isBlank()) return "page.locator('#" + id + "')";
        if (aria != null && !aria.isBlank()) return "page.getByLabel('" + aria + "')";
        if (text != null && !text.isBlank()) return "page.getByText('" + text + "')";
        if (placeholder != null && !placeholder.isBlank()) return "page.getByPlaceholder('" + placeholder + "')";
        if (name != null && !name.isBlank()) return "page.locator('[name=\"" + name + "\"]')";
        return "page.locator('" + tag + "')";
    }

    private double calculateConfidence(String id, String name, String text, String aria, String placeholder) {
        double score = 0.0;
        if (id != null && !id.isBlank()) score += 0.4;
        if (aria != null && !aria.isBlank()) score += 0.3;
        if (text != null && !text.isBlank()) score += 0.2;
        if (placeholder != null && !placeholder.isBlank()) score += 0.1;
        return Math.min(score, 1.0);
    }

    private List<String> altSelectors(String id, String name, String text, String placeholder, String aria, String tag) {
        List<String> alts = new ArrayList<>();
        if (aria != null && !aria.isBlank()) alts.add("page.getByLabel('" + aria + "')");
        if (text != null && !text.isBlank()) alts.add("page.getByText('" + text + "')");
        if (placeholder != null && !placeholder.isBlank()) alts.add("page.getByPlaceholder('" + placeholder + "')");
        if (name != null && !name.isBlank()) alts.add("page.locator('[name=\"" + name + "\"]')");
        alts.add("page.locator('" + tag + "')");
        return alts;
    }

    private void saveLocator(LocatorDef def) {
        try (Connection conn = db.connect()) {
            String sql = """
                INSERT INTO locators(page_name, page_url, element_name, best_selector, alt_selectors, confidence, tag, last_verified)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?);
            """;
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, def.pageName);
            ps.setString(2, def.pageUrl);
            ps.setString(3, def.elementName);
            ps.setString(4, def.bestSelector);
            ps.setString(5, def.altSelectors);
            ps.setDouble(6, def.confidence);
            ps.setString(7, def.tag);
            ps.setString(8, def.lastVerified);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
