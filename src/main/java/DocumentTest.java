import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DocumentTest {

    private Document createDraft() {
        return new Document("Title", "Original");
    }

    private Document createInReview() {
        Document doc = new Document("Title", "Original");
        doc.submit();
        return doc;
    }

    private Document createPublished() {
        Document doc = new Document("Title", "Original");
        doc.submit();
        doc.approve();
        return doc;
    }


    @Test
    void newDocumentStartsInDraft() {
        Document doc = createDraft();
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }


    @Test
    void draftEditUpdatesContentAndStaysDraft() {
        Document doc = createDraft();
        doc.edit("Updated");
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Updated", doc.getContent());
    }

    @Test
    void draftSubmitTransitionsToInReviewAndPreservesContent() {
        Document doc = createDraft();
        doc.submit();
        assertEquals(DocumentStatus.IN_REVIEW, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void draftApproveThrowsAndPreservesDocument() {
        Document doc = createDraft();
        assertThrows(IllegalStateException.class, doc::approve);
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void draftRejectThrowsAndPreservesDocument() {
        Document doc = createDraft();
        assertThrows(IllegalStateException.class, doc::reject);
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void draftUnpublishThrowsAndPreservesDocument() {
        Document doc = createDraft();
        assertThrows(IllegalStateException.class, doc::unpublish);
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    // --- IN_REVIEW State (2 valid, 3 invalid) ---

    @Test
    void inReviewApproveTransitionsToPublishedAndPreservesContent() {
        Document doc = createInReview();
        doc.approve();
        assertEquals(DocumentStatus.PUBLISHED, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void inReviewRejectTransitionsToDraftAndPreservesContent() {
        Document doc = createInReview();
        doc.reject();
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void inReviewEditThrowsAndPreservesDocument() {
        Document doc = createInReview();
        assertThrows(IllegalStateException.class, () -> doc.edit("Modified"));
        assertEquals(DocumentStatus.IN_REVIEW, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void inReviewSubmitThrowsAndPreservesDocument() {
        Document doc = createInReview();
        assertThrows(IllegalStateException.class, doc::submit);
        assertEquals(DocumentStatus.IN_REVIEW, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void inReviewUnpublishThrowsAndPreservesDocument() {
        Document doc = createInReview();
        assertThrows(IllegalStateException.class, doc::unpublish);
        assertEquals(DocumentStatus.IN_REVIEW, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    // --- PUBLISHED State (1 valid, 4 invalid) ---

    @Test
    void publishedUnpublishTransitionsToDraftAndPreservesContent() {
        Document doc = createPublished();
        doc.unpublish();
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void publishedEditThrowsAndPreservesDocument() {
        Document doc = createPublished();
        assertThrows(IllegalStateException.class, () -> doc.edit("Modified"));
        assertEquals(DocumentStatus.PUBLISHED, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void publishedSubmitThrowsAndPreservesDocument() {
        Document doc = createPublished();
        assertThrows(IllegalStateException.class, doc::submit);
        assertEquals(DocumentStatus.PUBLISHED, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void publishedApproveThrowsAndPreservesDocument() {
        Document doc = createPublished();
        assertThrows(IllegalStateException.class, doc::approve);
        assertEquals(DocumentStatus.PUBLISHED, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    @Test
    void publishedRejectThrowsAndPreservesDocument() {
        Document doc = createPublished();
        assertThrows(IllegalStateException.class, doc::reject);
        assertEquals(DocumentStatus.PUBLISHED, doc.getStatus());
        assertEquals("Title", doc.getTitle());
        assertEquals("Original", doc.getContent());
    }

    // --- Lifecycle & Independence ---

    @Test
    void completePublishingCycleWithRejectionAndResubmission() {
        Document doc = new Document("Design Patterns", "Version 1");
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());

        doc.edit("Version 2");
        doc.submit();
        assertEquals(DocumentStatus.IN_REVIEW, doc.getStatus());

        doc.reject();
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());

        doc.edit("Version 3");
        doc.submit();
        doc.approve();
        assertEquals(DocumentStatus.PUBLISHED, doc.getStatus());
        assertEquals("Version 3", doc.getContent());

        doc.unpublish();
        assertEquals(DocumentStatus.DRAFT, doc.getStatus());
        doc.edit("Version 4");
        assertEquals("Version 4", doc.getContent());
        assertEquals("Design Patterns", doc.getTitle());
    }

    @Test
    void twoDocumentsMaintainIndependentLifecycles() {
        Document doc1 = new Document("Doc 1", "Content 1");
        Document doc2 = new Document("Doc 2", "Content 2");

        doc1.submit();
        doc1.approve();

        doc2.edit("Updated Content 2");

        assertEquals(DocumentStatus.PUBLISHED, doc1.getStatus());
        assertEquals("Content 1", doc1.getContent());

        assertEquals(DocumentStatus.DRAFT, doc2.getStatus());
        assertEquals("Updated Content 2", doc2.getContent());
    }
}