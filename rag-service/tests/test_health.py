import pytest
from fastapi.testclient import TestClient
from rag_service.app.main import app

client = TestClient(app)


def test_health_endpoint():
    """Test /health endpoint returns UP status."""
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "UP"
    assert data["service"] == "alps-rag-service"


def test_health_endpoint_returns_json():
    """Test /health returns valid JSON."""
    response = client.get("/health")
    assert response.headers["content-type"] == "application/json"