BEGIN;
CREATE SCHEMA IF NOT EXISTS bi_sandbox;
SET LOCAL search_path TO bi_sandbox;
CREATE TABLE IF NOT EXISTS challenges (
 id varchar(64) PRIMARY KEY,title varchar(200) NOT NULL,description text NOT NULL,
 language text NOT NULL,duration_seconds integer CHECK(duration_seconds BETWEEN 60 AND 90),
 difficulty text NOT NULL,objective text NOT NULL,active boolean NOT NULL
);
CREATE TABLE IF NOT EXISTS attempts (
 id uuid PRIMARY KEY,user_id text NOT NULL,challenge_id text NOT NULL REFERENCES challenges,
 language text NOT NULL,status text NOT NULL,idempotency_key uuid NOT NULL,audio_object_key text,
 duration_ms int,created_at timestamptz NOT NULL,updated_at timestamptz NOT NULL,expires_at timestamptz,
 UNIQUE(user_id,idempotency_key)
);
CREATE TABLE IF NOT EXISTS scores (
 attempt_id uuid PRIMARY KEY REFERENCES attempts,total int NOT NULL,rank text NOT NULL,
 duration_score int,filler_score int,clarity_score int,word_count int,fillers_per_100 numeric,
 transcript text,tip text,stt_method text,prompt_version text,rubric_version text,created_at timestamptz
);
INSERT INTO challenges VALUES
 ('es','Presentación','Synthetic practice','ES',75,'EASY','PRESENTATION',true),
 ('en','Interview','Synthetic practice','EN',90,'MEDIUM','INTERVIEW',true)
ON CONFLICT DO NOTHING;
WITH sample AS (
 SELECT i, CASE WHEN i%7<3 THEN 'en' ELSE 'es' END AS challenge,
 (ARRAY['CREATED','UPLOADED','PROCESSING','REVIEW_REQUIRED','FAILED','SCORED','SCORED','SCORED','SCORED','SCORED'])[1+(i/30+i%30)%10] AS state,
 current_date-(i%30) + (i/30)*interval '1 hour' AS stamp
 FROM generate_series(0,299) i
)
INSERT INTO attempts SELECT md5('attempt'||i)::uuid,'learner-'||(i%61),challenge,upper(challenge),state,
 md5('key'||i)::uuid,CASE WHEN state<>'CREATED' THEN 'synthetic/'||i END,
 CASE WHEN state<>'CREATED' THEN 60000+(i*349)%30001 END,stamp,stamp+interval '1 minute',stamp+interval '30 days'
FROM sample ON CONFLICT DO NOTHING;
WITH parts AS (
 SELECT id,created_at,get_byte(uuid_send(id),0)%31 AS d,get_byte(uuid_send(id),1)%41 AS f,
 get_byte(uuid_send(id),2)%31 AS c FROM attempts WHERE status='SCORED'
), graded AS (SELECT *,d+f+c AS points FROM parts)
INSERT INTO scores SELECT id,points,CASE WHEN points<20 THEN 'Iron' WHEN points<40 THEN 'Bronze'
 WHEN points<60 THEN 'Silver' WHEN points<75 THEN 'Gold' WHEN points<90 THEN 'Platinum' ELSE 'Diamond' END,
 d,f,c,120+d,round((40-f)/4.0,2),NULL,NULL,'fake','demo','v1',created_at+interval '1 minute'
FROM graded ON CONFLICT DO NOTHING;
COMMIT;
