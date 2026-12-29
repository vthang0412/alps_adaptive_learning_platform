from fastapi import FastAPI
from fastapi.responses import JSONResponse

app = FastAPI(
    title="ALPS AI Service",
    version="0.1.0",
    description="Base Project AI Service skeleton per SRS v1.0"
)


@app.get("/health", tags=["health"])
async def health() -> JSONResponse:
    return JSONResponse(content={"status": "UP", "service": "alps-ai-service"})


@app.post("/predict", tags=["prediction"])
async def predict() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)


@app.post("/classify", tags=["classification"])
async def classify() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)


@app.post("/cluster", tags=["clustering"])
async def cluster() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)


@app.post("/recommend", tags=["recommendation"])
async def recommend() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)


@app.get("/model/info", tags=["model"])
async def model_info() -> JSONResponse:
    return JSONResponse(content={"detail": "Not Implemented"}, status_code=501)