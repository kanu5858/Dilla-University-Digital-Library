-- Add source and file_path columns to saved_book table
ALTER TABLE saved_book ADD COLUMN IF NOT EXISTS source TEXT NOT NULL DEFAULT 'online';
ALTER TABLE saved_book ADD COLUMN IF NOT EXISTS file_path TEXT;

-- Update existing records to have 'online' as default source
UPDATE saved_book SET source = 'online' WHERE source IS NULL;
