-- Token counts of the model calls made for a summary, as JSON from the processor
-- (same shape as chat_messages.usage). Summaries saved before this have none.
ALTER TABLE public.document_summaries ADD COLUMN usage TEXT;

CREATE INDEX idx_document_summaries_created
    ON public.document_summaries(created_at);
