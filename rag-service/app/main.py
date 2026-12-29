from fastapi import FastAPI
from fastapi.responses import JSONResponse

app = FastAPI(
    title="ALPS RAG Service",
    version="0.1.0",
    description="Base Project RAG/LLM Service skeleton per SRS v1.0"
)


@app.get("/health", tags=["health"])
async def health() -> JSONResponse:
    return JSONResponse(content={"status": "UP", "service": "alps-rag-service"})


@app.post("/documents/ingest", tags=["documents"])
async def ingest_documents() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)


@app.post("/documents/search", tags=["documents"])
async def search_documents() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)


@app.post("/chat", tags=["chat"])
async def chat() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)


@app.get("/model/info", tags=["model"])
async def model_info() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)