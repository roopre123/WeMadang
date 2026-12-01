-- ========================================
-- 스트리머
-- ========================================
CREATE TABLE streamers(
    id              BIGSERIAL       PRIMARY KEY,
    channel_hash    VARCHAR(64)     NOT NULL UNIQUE
        CHECK ( channel_hash ~ '^[0-9a-f]{64}$' ),
    created_at      timestamptz     NOT NULL DEFAULT now(),
    last_login_at   timestamptz     NOT NULL DEFAULT now()
);

COMMENT ON TABLE  streamers               IS '로그인한 스트리머 계정. 첫 로그인 때 생성. 원본 채널 ID와 닉네임은 저장하지 않음';
COMMENT ON COLUMN streamers.id            IS '스트리머 ID. 설정·기록 테이블이 이 값으로 연결';
COMMENT ON COLUMN streamers.channel_hash  IS '치지직 채널 ID의 HMAC-SHA256 값 (소문자 hex 64자). 원본 채널 ID 아님. 로그인할 때 이 값으로 찾음';
COMMENT ON COLUMN streamers.created_at    IS '가입 시각 (첫 로그인)';
COMMENT ON COLUMN streamers.last_login_at IS '마지막 로그인 시각. 로그인할 때마다 갱신. 오래 안 쓴 계정 판단에 사용';


-- ========================================
-- 스트리머 설정
-- ========================================
CREATE TABLE streamer_settings(
        streamer_id     BIGINT          PRIMARY KEY
            REFERENCES streamers (id) ON DELETE CASCADE,
        delay_ms        INT
            CHECK ( delay_ms BETWEEN 0 AND 15000 ),
        updated_at      timestamptz     NOT NULL DEFAULT now()
);

COMMENT ON TABLE  streamer_settings             IS '스트리머 설정. streamers와 1:1. 처음 저장할 때 생성, 스트리머를 지우면 같이 삭제';
COMMENT ON COLUMN streamer_settings.streamer_id IS '스트리머 (streamers.id)';
COMMENT ON COLUMN streamer_settings.delay_ms    IS '방송 딜레이 (밀리초, 0 ~ 15000). NULL이면 미설정, 게임에서는 0으로 계산';
COMMENT ON COLUMN streamer_settings.updated_at  IS '설정을 마지막으로 바꾼 시각';