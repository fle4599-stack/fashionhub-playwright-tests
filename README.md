# FashionHub Automated Tests (playwright + Java)

This repository contains UI and API automated test suites built with playwright Java and JUnit 5.

## Features
- **Page Object Model (POM)** pattern.
- **Cross-browser support** (Chromium, Firefox, WebKit/Safari).
- **Flexible Configuration**: Read environment options from CLI flags with fallback to `config.properties`.
- Console error log interception and screenshot assertions.

## Prerequisites
- Java JDK 17+ or 21+
- Maven

## How to Run Tests

### 1. Run with Default Settings (Config file)
```bash
mvn clean test