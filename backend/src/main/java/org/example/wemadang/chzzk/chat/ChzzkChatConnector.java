package org.example.wemadang.chzzk.chat;

import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.engineio.client.transports.WebSocket;
import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.common.ChzzkApiException;
import org.json.JSONObject;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.net.URISyntaxException;
import java.util.function.Consumer;

@Slf4j
@Component
public class ChzzkChatConnector {

    private final ApplicationEventPublisher eventPublisher;

    private final ChzzkClient client;

    public ChzzkChatConnector(ChzzkClient client,
                              ApplicationEventPublisher eventPublisher){
        this.client = client;
        this.eventPublisher = eventPublisher;
    }

    // 치지직 채팅 서버에 연결
    public Socket connect(String url, Long streamerId, String accessToken, Consumer<Socket> onClose) {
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

        socket.on(Socket.EVENT_CONNECT_ERROR, args ->{
                    log.warn("치지직 채팅 연결 실패 streamerId:{} 에러:{}",
                            streamerId, args[0].getClass().getSimpleName());
                    onClose.accept(socket);
                });   // 에러 종류만


        socket.on(Socket.EVENT_DISCONNECT, args -> {
                log.info("치지직 채팅 끊김 streamerId:{} 이유:{}", streamerId, args[0]);
                    onClose.accept(socket);
                });

        socket.on("SYSTEM", args -> onSystem(args[0], streamerId, accessToken, socket));

        socket.on("CHAT", args -> {
            onChat(args[0], streamerId);
        });

        // 4. 연결 시작
        socket.connect();

        return socket;
    }

    // 치지직 웹소켓 연결 후 세션키 정보 받기
    private void onSystem(Object message, Long streamerId, String accessToken, Socket socket) {
        try {
            JSONObject json = new JSONObject(message.toString());
            String type = json.getString("type");

            switch (type) {
                // 웹 소켓 연결 됨
                case "connected" -> {
                    String sessionKey = json.getJSONObject("data").getString("sessionKey");
                    client.subscribeChat(accessToken, sessionKey);
                }
                // 채팅 구독됨
                case "subscribed" -> log.info("채팅 구독됨 streamerId:{}", streamerId);

                // 그 외 나머지
                default -> log.info("치지직 안내 type:{} streamerId:{}", type, streamerId);
            }
        } catch (ChzzkApiException e) {
            // 채팅 구독 실패 하위 클래스에서 에러 위로 던져줌
            log.warn("채팅 구독 실패 streamerId:{} 이유:{}", streamerId, e.getMessage());
            socket.disconnect();
        } catch (RuntimeException e) {
            log.warn("치지직 안내 처리 실패 streamerId:{} 에러:{}", streamerId, e.getClass().getSimpleName());
        }
    }

    // 치지직 채팅 구독 이후 메세지 받기
    private void onChat(Object message, Long streamerId) {
        try{
            JSONObject json = new JSONObject(message.toString());

            String content = json.getString("content");
            String senderChannelId = json.getString("senderChannelId");

            JSONObject profile = json.getJSONObject("profile");
            String nickname = profile.getString("nickname");
            boolean isStreamer = profile.getString("userRoleCode").equals("streamer");
            long messageTime = json.getLong("messageTime");

            // 채팅 메세지 받아서 이벤트 발행
            eventPublisher.publishEvent(new ChatMessage(streamerId, senderChannelId,
                    nickname, isStreamer, content,  messageTime));
            log.info("채팅 받음 {}: {}", nickname, content);
        } catch (RuntimeException e) {
            log.warn("채팅 처리 실패 streamerId:{} 에러:{}", streamerId, e.getClass().getSimpleName());
        }
    }
}