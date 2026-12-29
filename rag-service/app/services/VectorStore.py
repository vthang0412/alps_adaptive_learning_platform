class VectorStore:
    """Skeleton vector store interface for RAG service."""
    
    def search(self, query: str, top_k: int = 5) -> List[dict]:
        """Search for similar vectors."""
        return []
    
    def add_documents(self, documents: List[dict]) -> bool:
        """Add documents to the vector store."""
        return False
    
    def get_collection_info(self) -> dict:
        """Get vector store collection information."""
        return {"name": "default", "document_count": 0}