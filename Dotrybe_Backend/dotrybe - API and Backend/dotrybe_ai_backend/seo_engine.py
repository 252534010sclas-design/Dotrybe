import pandas as pd
from seo_nlp import analyze_text_seo
from live_crawler import crawl_website
from llm_summarizer import summarize_with_llm

CRAWL_DATASET = r"C:\Users\dhanu\.cache\kagglehub\datasets\eliasdabbas\seocrawldatasets\versions\3\django.csv"

# Load dataset ONCE (important for speed)
crawl_df = pd.read_csv(CRAWL_DATASET, low_memory=False)

# -------------------------
# SEO SCORE (NO CSV)
# -------------------------
def calculate_seo_score(issues):
    score = 100

    penalties = {
        "Low content length": 20,
        "Missing H1 tag": 15,
        "Canonical tag missing": 15,
        "Images missing alt text": 10,
        "Website could not be reached": 40
    }

    for issue in issues:
        score -= penalties.get(issue, 5)

    return max(score, 0)


def run_seo_pipeline(url: str):

    clean_url = url.replace("https://", "").replace("http://", "").strip()

    row = crawl_df[crawl_df["url"].str.contains(clean_url, na=False)]

    # -------------------------
    # 1️⃣ DATA COLLECTION
    # -------------------------
    if not row.empty:
        row = row.iloc[0]
        text_data = {
            "title": str(row.get("title", "")),
            "h1": str(row.get("h1", "")),
            "body": str(row.get("body_text", "")),
            "canonical": str(row.get("canonical", "")),
            "img_alt": str(row.get("img_alt", ""))
        }
    else:
        text_data = crawl_website(clean_url)

    # -------------------------
    # 2️⃣ SITE NOT REACHABLE
    # -------------------------
    if not any(text_data.values()):
        issues = ["Website could not be reached"]
        suggestions = ["Check domain, DNS, or hosting availability"]
        score = calculate_seo_score(issues)
        summary = summarize_with_llm(clean_url, issues, suggestions)

        return {
            "issues": issues,
            "suggestions": suggestions,
            "seo_score": score,
            "summary": summary
        }

    # -------------------------
    # 3️⃣ NLP + TOKENIZATION
    # -------------------------
    issues, suggestions = analyze_text_seo(text_data)
    score = calculate_seo_score(issues)

    # -------------------------
    # 4️⃣ LLM SUMMARY
    # -------------------------
    if issues:
        summary = summarize_with_llm(clean_url, issues, suggestions)
    else:
        summary = f"The website {clean_url} follows good SEO practices with no major issues detected."

    return {
        "issues": issues,
        "suggestions": suggestions,
        "seo_score": score,
        "summary": summary
    }
