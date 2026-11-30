package com.app.silhouette.members;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.silhouette.commons.JwtUtil;
import com.app.silhouette.utils.SHA512;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwt;
    private final MembersServices mServ;

    public AuthController(JwtUtil jwt, MembersServices mServ) {
        this.jwt = jwt;
        this.mServ = mServ;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> user) throws Exception {

        String id = user.get("id");
        String pw = user.get("pw");

        if (id == null || id.isBlank() || pw == null || pw.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "아이디와 비밀번호를 모두 입력해 주세요."));
        }

        String password = SHA512.encrypt(pw);

        // 비밀번호가 일치하는 회원의 상태 확인 (비밀번호 일치 시에만 상태를 조회하여 계정 상태 노출 방지)
        String status = this.mServ.selectStatusByCredentials(id, password);

        if (status == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "아이디 또는 비밀번호가 일치하지 않습니다."));
        }

        if ("ACTIVE".equalsIgnoreCase(status)) {
            Map<String, String> result = new HashMap<>();
            String token = this.jwt.createToken(id);

            result.put("token", token);
            result.put("id", id);
            result.put("role", this.mServ.selectRole(id));

            return ResponseEntity.ok(result);
        }

        if ("WITHDRAWN".equalsIgnoreCase(status)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "탈퇴처리된 회원입니다."));
        }

        if ("SUSPENDED".equalsIgnoreCase(status)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "이용이 정지된 계정입니다. 관리자에게 문의해 주세요."));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "이용이 제한된 계정입니다. 관리자에게 문의해 주세요."));
    }
}