import requests
from bs4 import BeautifulSoup

def crawl_website(url: str):

    try:
        r = requests.get("https://" + url, timeout=10)
        soup = BeautifulSoup(r.text, "html.parser")

        return {
            "title": soup.title.text if soup.title else "",
            "h1": soup.find("h1").text if soup.find("h1") else "",
            "body": soup.get_text(separator=" ", strip=True),
            "canonical": soup.find("link", rel="canonical")["href"]
                if soup.find("link", rel="canonical") else "",
            "img_alt": " ".join(
                img.get("alt", "") for img in soup.find_all("img")
            )
        }

    except Exception:
        return {}
