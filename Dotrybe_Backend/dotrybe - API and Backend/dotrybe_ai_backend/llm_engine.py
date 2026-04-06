import subprocess

def generate_llm_summary(prompt: str) -> str:
    process = subprocess.run(
        ["ollama", "run", "mistral"],
        input=prompt,
        text=True,
        capture_output=True
    )
    return process.stdout.strip()
