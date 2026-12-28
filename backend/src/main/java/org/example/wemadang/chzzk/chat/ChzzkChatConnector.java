package org.example.wemadang.chzzk.chat;

import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.engineio.client.transports.WebSocket;
import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.common.ChzzkApiException;
import org.springframework.stereotype.Component;

import java.net.URISyntaxException;

@Slf4j
@Component
public class ChzzkChatConnector {

    // 치지직 채팅 서버에 연결
    public void connect(String url, Long streamerId) {
        // 1. 연결 설정
        IO.Options options = new IO.Options();
        options.reconnection = false;                          // 끊겨도 저절로 다시 연결하지 않음
        options.forceNew = true;                               // 부를 때마다 새로 연결
        options.timeout = 3000;                                // 3초 안에 안 되면 실패
        options.transports = new String[]{ WebSocket.NAME };   // 웹소켓으로만 연결

        // 2. 소켓 만들기 (아직 연결 전)
        Socket socket;
        try {
            socket = IO.socket(url, options);
        } catch (URISyntaxException e) {
            // e의 메시지에 연결 주소(인증값)가 들어 있어서 넘기지 않음
            throw new ChzzkApiException("치지직 채팅 연결 주소 형식이 올바르지 않음 streamerId:" + streamerId);
        }

        // 3. 일이 생기면 할 일 등록
        socket.on(Socket.EVENT_CONNECT, args ->
                log.info("치지직 채팅 연결됨 streamerId:{}", streamerId));

        socket.on(Socket.EVENT_CONNECT_ERROR, args ->
                log.warn("치지직 채팅 연결 실패 streamerId:{} 에러:{}",
                        streamerId, args[0].getClass().getSimpleName()));   // 에러 종류만

        socket.on(Socket.EVENT_DISCONNECT, args ->
                log.info("치지직 채팅 끊김 streamerId:{} 이유:{}", streamerId, args[0]));

        // 4. 연결 시작
        socket.connect();
    }
}