-- 1. 오버레이 키 컬럼 추가 (기존 데이터 때문에 처음엔 비어있어도 되게)
ALTER TABLE streamers ADD COLUMN overlay_key VARCHAR(32);

-- 2. 기존 줄에 무작위 키 채우기
UPDATE streamers
SET overlay_key = replace(gen_random_uuid()::text, '-', '')
WHERE overlay_key IS NULL;

-- 3. 이제 비어있으면 안되게
ALTER TABLE streamers ALTER COLUMN overlay_key SET NOT NULL;

-- 4. 같은 키가 두 개면 안됨 ( 키로 스트리머를 찾아야하니까 )
ALTER TABLE streamers ADD CONSTRAINT uq_streamers_overlay_key UNIQUE (overlay_key);

-- 5. 모양 검사 : 16바이트
ALTER TABLE streamers ADD CONSTRAINT ck_streamers_overlay_key CHECK (overlay_key ~ '^[0-9a-f]{32}$');

COMMENT ON COLUMN streamers.overlay_key IS '방송 화면(OBS) 주소에 들어가는 키. 무작위 32자. [주소 변경]하면 바뀜';