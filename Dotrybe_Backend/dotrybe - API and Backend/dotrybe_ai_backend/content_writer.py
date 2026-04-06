import requests
import json
import time

# Ollama API endpoint
OLLAMA_API = "http://localhost:11434/api/generate"


def generate_content(topic, tone):
    """
    Fully AI-driven content generation using an LLM (Ollama).
    This function will attempt multiple LLM calls with exponential backoff
    and a concise fallback prompt if the main prompt returns empty.

    NOTE: This intentionally does NOT return static/template text. If the
    LLM is unreachable, an exception is raised so callers know the AI
    generation failed instead of getting templated content.
    """
    # Try to generate with LLM, allow caller to handle failures
    return generate_with_llm(topic, tone)


def generate_with_llm(topic, tone):
    """
    Call Ollama API directly (faster than subprocess).
    Uses retries with exponential backoff. If the primary detailed prompt
    yields an empty response, a shorter fallback prompt is sent to the LLM
    (still AI-generated). If all attempts fail, raises an exception.
    """
    # primary detailed prompt
    detailed_prompt = (
        f"You are a professional content writer. Write a {tone} piece of content about: {topic}\n\n"
        "Requirements:\n"
        "- Keep it clear and engaging\n"
        "- Use simple language\n"
        "- Make it suitable for a mobile app\n"
        "- 200-300 words\n"
        "- Structure with introduction, 3 key points, and conclusion\n\n"
        "Write the content now:"
    )

    # fallback concise prompt (still AI-generated)
    concise_prompt = f"Write a clear, mobile-friendly 200-300 word {tone} description about {topic} with an intro, 3 key points, and a short conclusion."

    attempts = 5
    timeout = 60
    for attempt in range(1, attempts + 1):
        try:
            resp = requests.post(
                OLLAMA_API,
                json={
                    "model": "mistral",
                    "prompt": detailed_prompt,
                    "stream": False
                },
                timeout=timeout
            )

            if resp.status_code == 200:
                data = resp.json()
                # Ollama responses may vary; try common keys
                content = data.get("response") or data.get("text") or ""
                content = (content or "").strip()
                if content:
                    return content
            else:
                # log non-200 responses for debugging
                try:
                    print(f"LLM non-200 response (attempt {attempt}): {resp.status_code} {resp.text}")
                except Exception:
                    pass

            # if empty response, try concise prompt once
            if attempt == 1:
                # short retry with concise prompt and shorter timeout
                resp2 = requests.post(
                    OLLAMA_API,
                    json={"model": "mistral", "prompt": concise_prompt, "stream": False},
                    timeout=15
                )
                if resp2.status_code == 200:
                    data2 = resp2.json()
                    content2 = data2.get("response") or data2.get("text") or ""
                    content2 = (content2 or "").strip()
                    if content2:
                        return content2
                else:
                    try:
                        print(f"LLM concise non-200 response: {resp2.status_code} {resp2.text}")
                    except Exception:
                        pass

        except (requests.Timeout, requests.ConnectionError) as e:
            # exponential backoff
            wait = 2 ** attempt
            print(f"LLM attempt {attempt} failed: {e}. Retrying in {wait}s...")
            time.sleep(wait)
            continue
        except Exception as e:
            print(f"LLM unexpected error: {e}")
            time.sleep(1)
            continue

    # All attempts failed or produced empty output
    raise RuntimeError("AI content generation failed after multiple attempts")


def generate_instant_content(topic, tone):
    """
    DEPRECATED: kept for backward compatibility but now delegates to the
    LLM via a concise prompt. This ensures all outputs are AI-generated
    and not static templates.
    """
    concise_prompt = f"Write a 200-300 word {tone} piece about {topic} with an intro, three key points, and a short conclusion."
    # Attempt a short LLM call; let exceptions bubble up
    resp = requests.post(
        OLLAMA_API,
        json={"model": "mistral", "prompt": concise_prompt, "stream": False},
        timeout=15
    )
    if resp.status_code == 200:
        data = resp.json()
        content = data.get("response") or data.get("text") or ""
        content = (content or "").strip()
        if content:
            return content
    raise RuntimeError("AI fallback generation failed")
