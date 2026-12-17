public class InReviewState implements DocumentState {
    @Override
    public void edit(Document document, String content) {
        throw new IllegalStateException("Cannot edit a document in IN_REVIEW state.");
    }

    @Override
    public void submit(Document document) {
        throw new IllegalStateException("Document is already in IN_REVIEW state.");
    }

    @Override
    public void approve(Document document) {
        document.setState(new PublishedState());
    }

    @Override
    public void reject(Document document) {
        document.setState(new DraftState());
    }

    @Override
    public void unpublish(Document document) {
        throw new IllegalStateException("Cannot unpublish a document in IN_REVIEW state.");
    }

    @Override
    public DocumentStatus getStatus() {
        return DocumentStatus.IN_REVIEW;
    }
}