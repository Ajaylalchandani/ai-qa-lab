import httpx 
from pathlib import Path

BASE = "https://raw.githubusercontent.com/microsoft/playwright/main/docs/src"

PAGES = [
    "intro-js", "writing-tests-js", "locators", "test-assertions-js",
    "auth", "test-configuration-js", "test-retries-js", "test-timeouts-js",
    "trace-viewer", "api-testing-js", "mock", "test-fixtures-js",
    "test-parallel-js", "codegen", "best-practices-js", "actionability",
    "browsers", "test-annotations-js", "pom", "debug",
]

out_dir = Path(__file__).parent/"docs"
out_dir.mkdir(exist_ok=True)

for name in PAGES:
    r = httpx.get(f"{BASE}/{name}.md", timeout=30)
    r.raise_for_status()
    (out_dir/f"{name}.md").write_text(r.text, encoding="utf-8")
    print(f"saved {name}.md ({len(r.text)} characters)")

print(f"\nDone: {len(PAGES)} pages to {out_dir}")
