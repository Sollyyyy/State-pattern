public interface DocumentState {
    void edit(Document document, String content);
    void submit(Document document);
    void approve(Document document);
    void reject(Document document);
    void unpublish(Document document);
    DocumentStatus getStatus();
}