package org.example.wemadang.streamer.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// 딜레이 값 범위 밖일 때 400으로 응답
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidDelayException extends RuntimeException {

    public InvalidDelayException(String m, Throwable c) {
        super(m, c);
    }

    public InvalidDelayException(String m) {
        super(m);
    }
}
