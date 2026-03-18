-- Add tsvector column for full-text search
ALTER TABLE incidents ADD COLUMN search_vector tsvector;

-- Populate existing rows
UPDATE incidents SET search_vector =
    setweight(to_tsvector('english', coalesce(title, '')), 'A') ||
    setweight(to_tsvector('english', coalesce(description, '')), 'B');

-- GIN index for fast full-text search
CREATE INDEX idx_incidents_search ON incidents USING GIN(search_vector);

-- Trigger to auto-update search_vector on insert/update
CREATE OR REPLACE FUNCTION incidents_search_trigger() RETURNS trigger AS $$
BEGIN
    NEW.search_vector :=
        setweight(to_tsvector('english', coalesce(NEW.title, '')), 'A') ||
        setweight(to_tsvector('english', coalesce(NEW.description, '')), 'B');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_incidents_search
    BEFORE INSERT OR UPDATE OF title, description ON incidents
    FOR EACH ROW EXECUTE FUNCTION incidents_search_trigger();
