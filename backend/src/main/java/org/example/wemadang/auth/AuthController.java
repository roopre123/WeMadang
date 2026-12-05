package org.example.wemadang.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.example.wemadang.chzzk.client.ChzzkClient;
import org.example.wemadang.chzzk.client.dto.ChzzkAuthResponse;
import org.example.wemadang.common.ChzzkApiException;
import org.example.wemadang.common.Hasher;
import org.example.wemadang.streamer.domain.Streamer;
import org.example.wemadang.streamer.service.StreamerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Value("${app.front-url}")
    private String frontUrl;

    private final ChzzkClient chzzkClient;
    private final StreamerService streamerService;
    private final Hasher hasher;


    public AuthController(ChzzkClient chzzkClient,
                          StreamerService streamerService,
                          Hasher hasher
                          ) {
        this.hasher = hasher;
        this.chzzkClient = chzzkClient;
        this.streamerService = streamerService;
    }

    // 치지직 로그인 화면
    @GetMapping("/chzzk/login")
    public ResponseEntity<Void> loginPage(@RequestParam(required = false) String returnToPath,
                                          @RequestParam(required = false) String returnFromPath,
                                          HttpSession session) {

        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        session.setAttribute("chzzkOAuthState", state);
        session.setAttribute("loginReturnToPath", safeReturnPath(returnToPath));
        session.setAttribute("loginReturnFromPath", safeReturnPath(returnFromPath));

        String url = chzzkClient.buildLoginBuilder(state);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(url))
                .build();
    }

    // 치지직 로그인 콜백
    @GetMapping("/chzzk/callback")
    public ResponseEntity<Void> chzzkCallback(@RequestParam(required = false) String code,
                                              @RequestParam(required = false) String state,
                                              HttpSession session,
                                              HttpServletRequest request) {
        String loginState = (String) session.getAttribute("chzzkOAuthState");
        String returnToPath = (String) session.getAttribute("loginReturnToPath");
        session.removeAttribute("chzzkOAuthState");

        if(code == null || state == null || !state.equals(loginState)) {
            log.warn("치지직 로그인 실패: state 불일치 혹은 code 없음");
            return redirectToFront("/?login=fail");
        }

        ChzzkAuthResponse.TokenRequest token;
        ChzzkAuthResponse.UsersMe user;
        try{
            // 토큰 발급
            token = chzzkClient.requestToken(code, state);

            // 내 정보 조회 -> 서비스로
            user = chzzkClient.getMe(token.accessToken());

            String channelHash = hasher.hash(user.channelId());

            // 처음 로그인 했는지 아닌지 파악
            Optional<Streamer> result = streamerService.findByChannelHash(channelHash);


            // 세션 정보 저장
            request.changeSessionId();
            session.setAttribute("channelName", user.channelName());
            session.setAttribute("accessToken", token.accessToken());
            session.setAttribute("refreshToken", token.refreshToken());
            session.setAttribute("tokenExpiresAt", Instant.now().plusSeconds(Long.parseLong(token.expiresIn())));

            // 처음 회원가입 하는 사람은 동의 화면으로 감
            if (result.isEmpty()){

                session.setAttribute("hex", channelHash);
                return redirectToFront("/signup");
            }

            Streamer streamer = result.get();
            session.removeAttribute("hex");
            session.setAttribute("streamerId", streamer.getId());

            String redirectionPath = withResult(returnToPath, "login=ok");

            return redirectToFront(redirectionPath);

        } catch(ChzzkApiException e ){
            log.warn("치지직 로그인 실패: {}", e.getMessage());
            return redirectToFront("/?login=fail");
        }
    }

    private ResponseEntity<Void> redirectToFront(String path) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(frontUrl + path))
                .build();
    }

    private String safeReturnPath(String path) {
        if(path == null || !path.startsWith("/")) return "/";
        return path;
    }

    // 사용자 정보 조회 (헤더 사용)
    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {

        Long id = (Long) session.getAttribute("streamerId");
        String channelName = (String) session.getAttribute("channelName");

        return id == null
                ? Map.of("loggedIn", false)
                : Map.of("loggedIn", true, "channelName", channelName);
    }

    // 사용자 로그아웃
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }

    // 회원가입 진행 중인지 확인
    @GetMapping("/signup")
    public ResponseEntity<Void> checkSignup(HttpSession session) {
        String hex = (String) session.getAttribute("hex");

        if(hex != null && !hex.isBlank()) {
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 동의 다 하고 회원가입 진행
    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> agreeSignup(HttpSession session,
                                                           HttpServletRequest request) {
        String hex = (String) session.getAttribute("hex");

        if(hex == null || hex.isBlank()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        String returnToPath = (String) session.getAttribute("loginReturnToPath");

        try{
            Streamer streamer = streamerService.saveStreamer(hex);
            session.setAttribute("streamerId", streamer.getId());
            request.changeSessionId();

            String redirectionPath = withResult(returnToPath, "signup=ok");

            session.removeAttribute("hex");
            session.removeAttribute("loginReturnToPath");
            session.removeAttribute("loginReturnFromPath");

            return ResponseEntity.ok(Map.of("redirect", redirectionPath));
        }catch (Exception e){
            log.error("[/signup: Exception] = ", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 동의 안하고 회원가입 진행 안함
    @PostMapping("/signup/cancel")
    public ResponseEntity<Map<String, Object>> cancelSignup(HttpSession session) {
        String hex = (String) session.getAttribute("hex");
        if(hex == null || hex.isBlank()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        session.removeAttribute("hex");
        session.removeAttribute("channelName");
        session.removeAttribute("accessToken");
        session.removeAttribute("refreshToken");
        session.removeAttribute("tokenExpiresAt");

        String returnFromPath = (String) session.getAttribute("loginReturnFromPath");
        String redirectionPath = withResult(returnFromPath, "signup=cancel");

        session.removeAttribute("loginReturnToPath");
        session.removeAttribute("loginReturnFromPath");

        return ResponseEntity.ok(Map.of("redirect", redirectionPath));
    }

    // 로그인 할 때 기존 화면 및 파라미터 유지
    // 기존에 파라미터 있으면 login=ok를 &로 추가하고 없으면 ?로 시작한다.
    private String withResult(String path, String result) {
        String base = (path == null) ? "/" : path;
        return base + ((base.contains("?")) ? "&" : "?" ) + result;
    }
}
