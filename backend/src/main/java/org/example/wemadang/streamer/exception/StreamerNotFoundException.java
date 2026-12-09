package org.example.wemadang.streamer.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// 스트리머가 DB에 없을 때 (탈퇴 직후, 개발 중 DB 초기화 등) → 404
@ResponseStatus(HttpStatus.NOT_FOUND)
public class StreamerNotFoundException extends RuntimeException {

    // 어떤 id를 못 찾았는지 메시지에 남김 (키나 채널 정보는 넣지 않기)
    public StreamerNotFoundException(Long streamerId) {
        super("streamer not found: " + streamerId);
    }
}