ALTER TABLE transfers
ADD COLUMN reference VARCHAR(100);

UPDATE transfers
SET reference = 'LEGACY-' || id
WHERE reference IS NULL;

ALTER TABLE transfers
ALTER COLUMN reference SET NOT NULL;

ALTER TABLE transfers
ADD CONSTRAINT uk_transfer_reference UNIQUE (reference);