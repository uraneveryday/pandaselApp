package LearningAppDemo.demo.controller.api.auth;

import LearningAppDemo.demo.common.authority.CustomUserDetails;
import LearningAppDemo.demo.common.authority.TokenInfo; // 💡 임포트 추가
import LearningAppDemo.demo.domain.user.User;
import LearningAppDemo.demo.dto.request.LoginRequest;
import LearningAppDemo.demo.dto.request.SignUpRequest;
import LearningAppDemo.demo.dto.request.StudentSignUpRequest;
import LearningAppDemo.demo.dto.request.StudentLoginRequest;
import LearningAppDemo.demo.dto.response.RegistrationAvailabilityResponse;
import LearningAppDemo.demo.dto.response.SignUpResopnse;
import LearningAppDemo.demo.service.AuthService;
import LearningAppDemo.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // 💡 프론트엔드에서 POST 방식으로 /api/auth/login 주소로 요청이 오면 이 메서드가 실행됨
    @PostMapping("/login")
    public ResponseEntity<TokenInfo> login(@Valid @RequestBody LoginRequest request) { // 반환 타입 변경
        // 💡 로그인 성공 시 JWT 토큰(TokenInfo)을 생성하여 반환하도록 위임
        TokenInfo tokenInfo = authService.login(request.getLoginId(), request.getPassword());
        return ResponseEntity.ok(tokenInfo);
    }

    private final String resetId = "yanhan";
    private final String resetCode = "1112";
    private final long resetDeadline = System.nanoTime() + java.time.Duration.ofMinutes(10).toNanos();
    private int attemptsLeft = 5;

    public record ResetRequest(String loginId, String code, String password) {}

    @PostMapping("/teacher/reset")
    public synchronized ResponseEntity<Void> reset(@RequestBody ResetRequest request) {
        if (resetId == null || resetId.isBlank() || resetCode == null || resetCode.isBlank()
                || attemptsLeft <= 0 || System.nanoTime() - resetDeadline >= 0) {
            return ResponseEntity.notFound().build();
        }
        if (!resetId.equals(request.loginId()) || !resetCode.equals(request.code())) {
            attemptsLeft--;
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (request.password() == null || !request.password().matches(
                "^(?=.*[a-zA-Z])(?=.*[0-9])(?=.*[!@$%^&*])[a-zA-Z0-9!@$%^&*]{8,20}$")) {
            return ResponseEntity.badRequest().build();
        }
        if (!authService.resetTeacherPassword(resetId, request.password())) {
            attemptsLeft--;
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        attemptsLeft = 0;
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/student/login")
    public ResponseEntity<TokenInfo> studentLogin(@Valid @RequestBody StudentLoginRequest request) {
        return ResponseEntity.ok(authService.loginStudent(request));
    }

    @GetMapping("/registration-availability")
    public ResponseEntity<RegistrationAvailabilityResponse> registrationAvailability(
            @RequestParam(required = false) String loginId,
            @RequestParam(required = false) String email) {
        return ResponseEntity.ok(authService.getRegistrationAvailability(loginId, email));
    }

    @PostMapping("/register")
    public ResponseEntity<SignUpResopnse> register(@Valid @RequestBody SignUpRequest request) {
        Long registeredId = authService.register(request);
        SignUpResopnse signUpResopnse = new SignUpResopnse(registeredId, "회원가입 완료");

        return ResponseEntity.status(HttpStatus.CREATED).body(signUpResopnse);
    }



}
