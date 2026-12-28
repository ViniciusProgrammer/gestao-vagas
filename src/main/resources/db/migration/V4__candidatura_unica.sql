alter table apply_jobs add constraint uk_apply_candidate_job unique (candidate_id, job_id);
