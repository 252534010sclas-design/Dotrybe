from nltk.tokenize import word_tokenize

def analyze_text_seo(data):
    issues = []
    suggestions = []

    body = data.get("body", "")
    title = data.get("title", "")
    h1 = data.get("h1", "")
    canonical = data.get("canonical", "")
    img_alt = data.get("img_alt", "")

    # Word count
    word_count = len(word_tokenize(body)) if body else 0

    if word_count < 300:
        issues.append("Low content length")
        suggestions.append("Increase meaningful content")

    if not h1 or h1.strip() == "":
        issues.append("Missing H1 tag")
        suggestions.append("Add a clear H1 heading")

    if not canonical or canonical.strip() == "":
        issues.append("Canonical tag missing")
        suggestions.append("Add canonical tag")

    if not img_alt or img_alt.strip() == "":
        issues.append("Images missing alt text")
        suggestions.append("Add descriptive alt text to images")

    return issues, suggestions
