from pydantic import BaseModel, Field
from typing import Optional


class PredictionRequest(BaseModel):
    """Request schema for /predict endpoint."""
    student_id: int = Field(..., description="ID của sinh viên")
    features: Optional[dict] = Field(None, description="Đặc trưng đầu vào")


class PredictionResponse(BaseModel):
    """Response schema for /predict endpoint."""
    prediction: Optional[str] = Field(None, description="Kết quả dự đoán")
    confidence: Optional[float] = Field(None, description="Confidence score")
    model_version: Optional[str] = Field(None, description="Phiên bản model")


class ClassificationRequest(BaseModel):
    """Request schema for /classify endpoint."""
    student_id: int = Field(..., description="ID của sinh viên")
    features: Optional[dict] = Field(None, description="Đặc trưng đầu vào")


class ClassificationResponse(BaseModel):
    """Response schema for /classify endpoint."""
    class_label: Optional[str] = Field(None, description="Nhãn phân loại")
    probability: Optional[float] = Field(None, description="Xác suất")


class ClusterRequest(BaseModel):
    """Request schema for /cluster endpoint."""
    student_id: int = Field(..., description="ID của sinh viên")
    features: Optional[dict] = Field(None, description="Đặc trưng đầu vào")


class ClusterResponse(BaseModel):
    """Response schema for /cluster endpoint."""
    cluster_id: Optional[int] = Field(None, description="ID cụm")
    cluster_label: Optional[str] = Field(None, description="Nhãn cụm")


class RecommendationRequest(BaseModel):
    """Request schema for /recommend endpoint."""
    student_id: int = Field(..., description="ID của sinh viên")
    n_recommendations: int = Field(5, description="Số lượng đề xuất")


class RecommendationResponse(BaseModel):
    """Response schema for /recommend endpoint."""
    recommended_courses: list[str] = Field(
        default_factory=list, description="Danh sách khóa học đề xuất"
    )
    explanation: Optional[str] = Field(None, description="Giải thích cho đề xuất")