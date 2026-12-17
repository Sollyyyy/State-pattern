public class PublishedState implements DocumentState {
    @Override
    public void edit(Document document, String content) {
        throw new IllegalStateException("Cannot edit a document in PUBLISHED state.");
    }

    @Override
    public void submit(Document document) {
        throw new IllegalStateException("Cannot submit a document in PUBLISHED state.");
    }

    @Override
    public void approve(Document document) {
        throw new IllegalStateException("Document is already in PUBLISHED state.");
    }

    @Override
    public void reject(Document document) {
        throw new IllegalStateException("Cannot reject a document in PUBLISHED state.");
    }

    @Override
    public void unpublish(Document document) {
        document.setState(new DraftState());
    }

    @Override
    public DocumentStatus getStatus() {
        return DocumentStatus.PUBLISHED;
    }
}