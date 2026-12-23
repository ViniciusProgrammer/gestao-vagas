UPDATE apply_jobs SET status = 'EM_ANALISE' WHERE status IS NULL;
ALTER TABLE apply_jobs ALTER COLUMN status SET NOT NULL;