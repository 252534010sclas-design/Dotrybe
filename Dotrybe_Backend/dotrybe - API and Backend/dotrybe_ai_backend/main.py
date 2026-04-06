from fastapi import FastAPI, UploadFile, File, Form, Request
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

from seo_engine import run_seo_pipeline
from content_writer import generate_content
from fastapi.responses import JSONResponse
from caption_generator import generate_captions

app = FastAPI()

# Enable CORS so the mobile app (and other clients) can call the API directly
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# -----------------------------
# SEO REQUEST MODEL
# -----------------------------
class SeoRequest(BaseModel):
    url: str

class ContentRequest(BaseModel):
    topic: str
    tone: str

class CaptionRequest(BaseModel):
    platform: str
    tone: str
    description: str = ""

# -----------------------------
# SEO ANALYSIS (EXISTING)
# -----------------------------
@app.post("/seo-analyze")
def seo_analyze(req: SeoRequest):
    result = run_seo_pipeline(req.url)

    return {
        "status": True,
        "seo_score": result["seo_score"],
        "issues": result["issues"],
        "suggestions": result["suggestions"],
        "summary": result["summary"]
    }

# -----------------------------
# CONTENT WRITING (NEW)
# -----------------------------
@app.post("/generate-content")
def generate_content_api(req: ContentRequest):
    try:
        content = generate_content(
            req.topic,
            req.tone
        )

        return {
            "status": True,
            "content": content
        }
    except Exception as e:
        # Return a JSON 503 so callers know the AI backend failed
        return JSONResponse(status_code=503, content={
            "status": False,
            "message": "AI generation failed: " + str(e)
        })

# -----------------------------
# IMAGE CAPTION GENERATOR (NEW)
# Accepts JSON request with platform, tone, and description
# Image upload support can be added later
# -----------------------------
@app.post("/generate-caption")
async def generate_caption_api(request: Request):
    """
    Accept either application/json {platform,tone,description}
    or multipart/form-data with fields platform,tone,description and file field `image`.
    """
    platform = ""
    tone = ""
    description = ""
    image_path = None

    # Determine content type and parse accordingly
    content_type = request.headers.get("content-type", "")
    try:
        if content_type.startswith("application/json"):
            data = await request.json()
            platform = data.get("platform", "")
            tone = data.get("tone", "")
            description = data.get("description", "")
        else:
            form = await request.form()
            platform = form.get("platform", "")
            tone = form.get("tone", "")
            description = form.get("description", "")
            image = form.get("image")
            # `image` will be an UploadFile-like object when sent as multipart
            if image and hasattr(image, "filename") and image.filename:
                try:
                    import tempfile
                    import os as _os
                    with tempfile.NamedTemporaryFile(delete=False, suffix=_os.path.splitext(image.filename)[1] or ".jpg") as tmp_file:
                        contents = await image.read()
                        tmp_file.write(contents)
                        image_path = tmp_file.name
                except Exception as e:
                    print(f"Image save error: {e}")
    except Exception as e:
        print(f"Caption request parse error: {e}")

    # Generate captions with AI using description, platform and optional image
    captions = generate_captions(
        platform=platform or "instagram",
        tone=tone or "engaging",
        description=description or "",
        image_path=image_path
    )

    # Clean up temp image if created
    if image_path:
        try:
            import os
            os.remove(image_path)
        except:
            pass

    return {
        "status": True,
        "platform": platform,
        "tone": tone,
        "captions": captions
    }
