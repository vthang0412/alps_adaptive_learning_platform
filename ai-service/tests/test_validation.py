import pytest
from fastapi.testclient import TestClient
from ai_service.app.main import app
from ai_service.app.schemas.prediction import PredictionRequest


client = TestClient(app)


def test_prediction_request_validation():
    """Test that Pydantic validation works for prediction requests."""
    # Test with valid data
    valid_data = {"student_id": 1, "features": {"gpa": 3.5}}
    response = client.post("/predict", json=valid_data)
    # Should at least validate and not 422
    assert response.status_code != 422


def test_prediction_request_missing_required():
    """Test that missing required fields cause validation error."""
    # Test with missing student_id
    invalid_data = {"features": {"gpa": 3.5}}
    response = client.post("/predict", json=invalid_data)
    # 422 is expected for missing required fields
    assert response.status_code == 422