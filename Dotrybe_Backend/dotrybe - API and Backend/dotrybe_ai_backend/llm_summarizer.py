import subprocess
from llm_engine import generate_llm_summary

OLLAMA_PATH = r"C:\Users\dhanu\AppData\Local\Programs\Ollama\ollama.exe"
TIMEOUT_SECONDS = 45  # Fast timeout - balance between LLM quality and speed

def summarize_with_llm(url, issues, suggestions):
    """
    Generate SEO summary using LLM with optimized fast prompt.
    Falls back to instant summary if LLM is unavailable.
    """
    
    if not issues:
        return (
            f"✅ SEO Analysis Complete\n\n"
            f"Website: {url}\n\n"
            f"🟢 Status: No critical SEO issues detected\n"
            f"The website follows good SEO practices."
        )

    # Ultra-fast, concise prompt for LLM
    prompt = f"""SEO Report for {url}

Issues: {', '.join(issues[:3])}
Fixes: {', '.join(suggestions[:3])}

Generate ONLY 3-4 lines max. Format:
Score: X/100
Critical: X | Medium: X
Top fix: [one line only]
Timeline: Quick/Medium/Long"""

    try:
        # Fast subprocess call with short timeout
        result = subprocess.run(
            [OLLAMA_PATH, "run", "mistral"],
            input=prompt,
            text=True,
            capture_output=True,
            timeout=TIMEOUT_SECONDS,
            encoding="utf-8",
            errors="ignore"
        )
        
        if result.returncode == 0 and result.stdout.strip():
            response = result.stdout.strip()
            # If response is too long, truncate
            if len(response) > 500:
                response = response[:500]
            return response
        else:
            return generate_fallback_summary(url, issues, suggestions)
            
    except subprocess.TimeoutExpired:
        # Timeout - use fallback
        return generate_fallback_summary(url, issues, suggestions)
    except Exception as e:
        # Any other error - use fallback
        return generate_fallback_summary(url, issues, suggestions)


def generate_fallback_summary(url, issues, suggestions):
    """Instant fallback summary - no external calls"""
    
    score = max(100 - (len(issues) * 15), 0)
    critical = len([i for i in issues if any(x in i.lower() for x in ["missing", "not", "fail"])])
    medium = len(issues) - critical
    
    summary = f"""📊 SEO Analysis

Website: {url}
Score: {score}/100
Critical: {critical} | Medium: {medium}

Issues: {', '.join(issues[:3])}
Fixes: {', '.join(suggestions[:2])}

Timeline: {'Quick' if len(issues) < 3 else 'Medium'}"""
    
    return summary
