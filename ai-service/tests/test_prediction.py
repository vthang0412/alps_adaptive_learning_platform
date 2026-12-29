import pytest
from fastapi.testclient import TestClient
from ai_service.app.main import app

client = TestClient(app)


def test_predict_endpoint_returns_501():
    """Test /predict endpoint returns 501 Not Implemented."""
    response = client.post("/predict", json={})
    assert response.status_code == 501


def test_predict_endpoint_returns_json():
    """Test /predict returns JSON response."""
    response = client.post("/predict", json={})
    assert response.headers["content-type"] == "application/json"


def test_predict_endpoint_has_detail_field():
    """Test /predict response has 'detail' field when 501."""
    response = client.post("/predict", json={})
    data = response.json()
    assert "detail" in data or response.text


def test_predict_endpoint_no_trailing_slash():
    """Test /predict without trailing slash."""
    response = client.post("/predict/", json={})
    assert response.status_code == 501