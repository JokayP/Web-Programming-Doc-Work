# SkillCheck BI sandbox (DEV only)

From the repository root in Bash, export GRAFANA_ADMIN_PASSWORD, BI_DB_PASSWORD, BI_READER_PASSWORD and BI_SALT. Use distinct generated values. Run `bash scripts/bi-sandbox.sh up`, sign in as admin at http://127.0.0.1:3001 and open SkillCheck. Run `bash scripts/bi-sandbox.sh down` to remove this sandbox and its database volume.

| View | Grain and measure |
| --- | --- |
| v_attempts_daily | Attempts by creation day and language |
| v_funnel | Cumulative stage counts and loss from the preceding stage. First stage has no drop-off. Upload is inferred from status or stored object, processing from processing/scored/review status. Failed attempts without stage history can undercount processing. |
| v_score_components | One scored attempt, language, date, salted learner hash, total and component points |
| v_rank_distribution | Scored attempts by language and rank |
| v_filler_per_language | Daily word-count-weighted fillers per 100 words by language |
| v_failure_rate | Daily percentages failed or awaiting review, by language, denominator all attempts |

After V5/V6 exist, run 000_roles.sql then 001_bi_views.sql with psql as the trusted view owner on the target database, using `-v ON_ERROR_STOP=1`, `-v reader_password=...`, `-v source_schema=public` and `-v salt=...` as applicable. Use a dedicated bi_reader without inherited source-table grants. Point Grafana at BI_DB_ADDRESS (host:port) and BI_DATABASE, supply BI_READER_PASSWORD and set BI_SSLMODE for the target TLS policy. The sandbox seed is only for the disposable database.
