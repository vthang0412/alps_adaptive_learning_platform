from pydantic import BaseModel, Field
from typing import Optional, List


class IngestRequest(BaseModel):
    """Request schema for /documents/ingest endpoint."""
    document_text: str = Field(..., description="Văn bản tài liệu cần ingest")
    metadata: Optional[dict] = Field(None, description="Metadata bổ sung")


class IngestResponse(BaseModel):
    """Response schema for /documents/ingest endpoint."""
    document_id: str = Field(..., description="ID tài liệu đã ingest")
    status: str = Field(..., description="Trạng thái ingest")


class SearchRequest(BaseModel):
    """Request schema for /documents/search endpoint."""
    query: str = Field(..., description="Câu hỏi tìm kiếm")
    top_k: int = Field(5, description="Số lượng kết quả tối đa")


class SearchResponse(BaseModel):
    """Response schema for /documents/search endpoint."""
    results: List[dict] = Field(default_factory=list, description="Kết quả tìm kiếm")
    execution_time: Optional[float] = Field(None, description="Thời gian thực thi")


class ChatRequest(BaseModel):
    """Request schema for /chat endpoint."""
    message: str = Field(..., description="Tin nhắn người dùng")
    conversation_id: Optional[str] = Field(None, description="ID cuộc hội thoại")


class ChatResponse(BaseModel):
    """Response schema for /chat endpoint."""
    response: str = Field(..., description="Câu trả lời từ hệ thống")
    sources: List[dict] = Field(default_factory=list, description="Nguồn tham考")
    execution_time: Optional[float] = Field(None, description="Thời gian thực thi")