# Dream Portal — Automated Test Suite 🌙

> **QA Intern Assignment**: Selenium (Java) + TestNG automation with AI-based validation  
> **Target**: [https://arjitnigam.github.io/myDreams/](https://arjitnigam.github.io/myDreams/)

---

## 📋 Table of Contents

- [Project Overview](#-project-overview)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Setup & Installation](#-setup--installation)
- [Configuration](#️-configuration)
- [Running Tests](#-running-tests)
- [Test Coverage](#-test-coverage)
- [AI Integration](#-ai-integration-bonus)
- [Allure Report](#-allure-report)
- [Design Patterns](#-design-patterns)

---

## 🌟 Project Overview

This is a complete functional test automation suite for the **Dream Portal** website, covering:

| Page | Tests |
|------|-------|
| `index.html` (Home) | Loading animation, main content, "My Dreams" button, tab navigation |
| `dreams-diary.html` (Diary) | 10 entries, Good/Bad types, column completeness, counts |
| `dreams-total.html` (Summary) | All stats (Good=6, Bad=4, Total=10, Recurring=2), consistency checks |
| AI Bonus | OpenAI-based dream name classification vs table data |

**Total: 31 tests** across 4 test suites.

---

## 🛠 Tech Stack

| Tool | Purpose |
|------|---------|
| **Java 11** | Core language |
| **Selenium 4.18** | Browser automation |
| **TestNG 7.9** | Test framework & assertions |
| **WebDriverManager 5.7** | Auto-downloads ChromeDriver |
| **Allure 2.25** | Beautiful HTML test reports |
| **Log4j2** | Structured logging to console + rolling file |
| **OkHttp 4.12** | HTTP client for OpenAI REST API |
| **Gson 2.10** | JSON parsing for API responses |
| **Maven** | Build & dependency management |

---

## 📁 Project Structure

```
dream-portal-tests/
│
├── pom.xml                              # Maven build configuration
├── README.md                            # This file
├── .gitignore
│
├── screenshots/                         # Auto-created — test screenshots
├── logs/                                # Auto-created — log files
│
└── src/test/
    ├── resources/
    │   ├── config.properties            # ⚙️  All configuration (URLs, waits, API key)
    │   ├── testng.xml                   # TestNG suite definition
    │   └── log4j2.xml                   # Logging configuration
    │
    └── java/com/dreamportal/
        │
        ├── pages/                       # 📄 Page Object Model
        │   ├── BasePage.java            #    Shared driver utilities
        │   ├── HomePage.java            #    index.html POM
        │   ├── DreamsDiaryPage.java     #    dreams-diary.html POM
        │   └── DreamsTotalPage.java     #    dreams-total.html POM
        │
        ├── tests/                       # 🧪 Test Classes
        │   ├── BaseTest.java            #    Driver lifecycle management
        │   ├── HomePageTest.java        #    7 tests for home page
        │   ├── DreamsDiaryTest.java     #    8 tests for diary table
        │   ├── DreamsTotalTest.java     #    10 tests for summary stats
        │   └── AIDreamValidationTest.java  # 6 AI-based tests (bonus)
        │
        ├── ai/
        │   └── DreamClassifier.java     # 🤖 OpenAI + heuristic classifier
        │
        └── utils/
            ├── ConfigManager.java       # Singleton config reader
            ├── DriverManager.java       # ThreadLocal WebDriver factory
            ├── WaitUtil.java            # Explicit wait helpers
            ├── ScreenshotUtil.java      # Screenshot capture + Allure attach
            └── TestListener.java        # TestNG listener (logging + screenshots)
```

---

## ✅ Prerequisites

1. **Java 11+** — `java -version`
2. **Maven 3.6+** — `mvn -version`
3. **Google Chrome** (latest) — WebDriverManager auto-downloads the matching ChromeDriver
4. **Internet connection** — Tests run against the live GitHub Pages site

---

## ⚙️ Setup & Installation

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/dream-portal-tests.git
cd dream-portal-tests
```

### 2. Install dependencies

```bash
mvn clean install -DskipTests
```

---

## 🔧 Configuration

All settings live in `src/test/resources/config.properties`:

```properties
# Browser (chrome | firefox | edge)
browser=chrome
headless=false

# URLs (pre-configured)
base.url=https://arjitnigam.github.io/myDreams/

# OpenAI (optional — heuristic fallback used if not set)
openai.api.key=YOUR_OPENAI_API_KEY_HERE
openai.model=gpt-3.5-turbo
```

### Setting the OpenAI API Key

**Option A** — Edit `config.properties` directly (don't commit this!):
```
openai.api.key=sk-proj-xxxxxxxxxxxx
```

**Option B** — Pass as Maven system property (recommended for CI):
```bash
mvn test -Dopenai.api.key=sk-proj-xxxxxxxxxxxx
```

> 💡 **No API key?** No problem! The `DreamClassifier` automatically falls back to a  
> keyword-based heuristic classifier. All AI tests will still run and pass.

---

## 🚀 Running Tests

### Run all tests
```bash
mvn clean test
```

### Run only a specific test class
```bash
mvn test -Dtest=HomePageTest
mvn test -Dtest=DreamsDiaryTest
mvn test -Dtest=DreamsTotalTest
mvn test -Dtest=AIDreamValidationTest
```

### Run in headless mode
```bash
mvn test -Dheadless=true
```

### Run with a different browser
```bash
mvn test -Dbrowser=firefox
```

### Run with real OpenAI key
```bash
mvn test -Dopenai.api.key=sk-xxxx
```

---

## 🧪 Test Coverage

### Part 1: Core Functional Tests (25 tests)

#### 🏠 Home Page (`HomePageTest.java`) — 7 Tests

| Test | Description | Severity |
|------|-------------|----------|
| `testPageTitle` | Title contains "Dream" | Minor |
| `testLoadingAnimationAppears` | Loader is visible after page load | Critical |
| `testLoadingAnimationDisappears` | Loader disappears within 8s | Critical |
| `testMainContentVisibleAfterLoading` | Main content shows after loading | Critical |
| `testMyDreamsButtonVisible` | "My Dreams" button is displayed | Critical |
| `testMyDreamsOpensDiaryInNewTab` | New tab opens dreams-diary.html | Blocker |
| `testMyDreamsOpensTotalInNewTab` | New tab opens dreams-total.html | Blocker |

#### 📖 Dreams Diary (`DreamsDiaryTest.java`) — 8 Tests

| Test | Description | Severity |
|------|-------------|----------|
| `testDiaryPageLoads` | Page and table are visible | Critical |
| `testExactlyTenDreamEntries` | Exactly 10 rows in table | Blocker |
| `testDreamTypesAreOnlyGoodOrBad` | Types are only "Good" or "Bad" | Blocker |
| `testAllRowsHaveAllColumnsFilled` | No empty cells in any row | Critical |
| `testTableHasCorrectHeaders` | 3 headers present | Normal |
| `testDaysAgoValuesAreNotEmpty` | Days Ago values are non-empty | Normal |
| `testGoodDreamCount` | Good dreams = 6 | Critical |
| `testBadDreamCount` | Bad dreams = 4 | Critical |

#### 📊 Dreams Total (`DreamsTotalTest.java`) — 10 Tests

| Test | Description | Severity |
|------|-------------|----------|
| `testSummaryPageLoads` | Page and table visible | Critical |
| `testGoodDreamsCountIs6` | Good = 6 | Blocker |
| `testBadDreamsCountIs4` | Bad = 4 | Blocker |
| `testTotalDreamsCountIs10` | Total = 10 | Blocker |
| `testRecurringDreamsCountIs2` | Recurring = 2 | Blocker |
| `testStatsMathConsistency` | Good + Bad = Total | Critical |
| `testFlyingOverMountainsIsRecurring` | "Flying over mountains" appears 2x | Critical |
| `testLostInMazeIsRecurring` | "Lost in maze" appears 2x | Critical |
| `testDiaryCountMatchesTotalPageCount` | Cross-page count check | Critical |
| `testAllExpectedRecurringDreams` | Both recurring dreams verified | Normal |

---

### Part 2: AI Validation Tests (6 tests) — Bonus

#### 🤖 AI Tests (`AIDreamValidationTest.java`)

| Test | Description |
|------|-------------|
| `testMonsterChaseIsClassifiedAsBad` | "Monster chase" → Bad |
| `testFlyingOverMountainsIsClassifiedAsGood` | "Flying over mountains" → Good |
| `testLostInMazeIsClassifiedAsBad` | "Lost in maze" → Bad |
| `testAIClassificationMatchesTableForAllDreams` | All 10 dreams classified, ≥70% match rate |
| `testAIClassificationIsConsistent` | Same input = same output |
| `testAIClassifierHandlesEdgeCases` | No crashes on unusual inputs |

---

## 🤖 AI Integration (Bonus)

The `DreamClassifier` works in two modes:

### Mode 1: OpenAI GPT (when API key is set)
- Uses `gpt-3.5-turbo` via the Chat Completions API
- System prompt: "Classify dream as 'Good' or 'Bad' — respond with one word only"
- Temperature = 0.0 for deterministic results

### Mode 2: Heuristic Fallback (no API key needed)
- Keyword-based classification
- Bad keywords: monster, chase, lost, maze, fall, dark, death, ghost, ...
- Good keywords: fly, flying, paradise, love, treasure, magic, achievement, ...

### Example
```java
DreamClassifier classifier = new DreamClassifier();
String result = classifier.classify("Monster chase");   // "Bad"
String result2 = classifier.classify("Flying over mountains"); // "Good"
```

---

## 📊 Allure Report

After running tests, generate and view the Allure report:

```bash
# Generate report
mvn allure:report

# View report in browser
mvn allure:serve
```

Or install Allure CLI globally:
```bash
# Windows (scoop)
scoop install allure

# View
allure serve target/allure-results
```

The report includes:
- ✅ Pass/Fail status per test
- 📸 Screenshots attached to each test
- 📋 Step-by-step Allure @Step breakdown
- 🗒️ AI classification summary tables

---

## 🏗 Design Patterns

### Page Object Model (POM)
Every page has its own class extending `BasePage`:
```
HomePage → index.html
DreamsDiaryPage → dreams-diary.html
DreamsTotalPage → dreams-total.html
```

### ThreadLocal WebDriver
`DriverManager` uses `ThreadLocal<WebDriver>` for parallel test safety.

### Configuration as Code
`ConfigManager` (singleton) reads `config.properties` with system property override support — no hardcoded values anywhere.

### Listener Pattern
`TestListener` implements `ITestListener` to capture screenshots and log lifecycle events automatically.

---

## 📸 Screenshots

Screenshots are saved to `screenshots/` automatically on test pass and fail.  
File naming: `PASSED_testName_2024-01-15_12-30-45.png`

---

## 👤 Author

**Your Name**  
QA Intern Assignment — Dream Portal Automation  
Submitted to: `qawingify` (GitHub)

---

*Built with ❤️ using Selenium 4 + TestNG + Allure*
