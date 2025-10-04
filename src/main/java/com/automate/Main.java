package com.automate;

import com.automate.scanner.AutoMateLocatorScanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
        AutoMateLocatorScanner scanner = new AutoMateLocatorScanner("automate.db");
        scanner.scanPage("Login Page", "https://example.com/login");
    }
}
