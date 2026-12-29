import pytest
from fastapi.testclient import TestClient
from ai_service.app.main import app

client = TestClient(app)


def test_health_endpoint():
    """Test /health endpoint returns UP status."""
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "UP"
    assert data["service"] == "alps-ai-service"


def test_health_endpoint_returns_json():
    """Test /health returns valid JSON."""
    response = client.get("/health")
    assert response.headers["content-type"] == "application/json"


def test_health_endpoint_no_trailing_slash():
    """Test /health without trailing slash also works."""
    response = client.get("/health/")
    # FastAPI typically redirects or handles this
    assert response.status_code in [200, 308]