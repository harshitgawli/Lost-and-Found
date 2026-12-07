
package com.campus.lostfound.controller;

import com.campus.lostfound.dto.LoginRequestDTO;
import com.campus.lostfound.dto.RegisterRequestDTO;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.JwtService;
import com.campus.lostfound.service.UserService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")

public class UserController {

    private final UserService userService;
    private final JwtService jwtService;
    @Value("${app.cookie.secure:false}")
private boolean cookieSecure;

@Value("${app.cookie.same-site:Lax}")
private String cookieSameSite;

    public UserController(UserService userService,
                          JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

   private ResponseCookie createAuthCookie(String email) {

    String token = jwtService.generateToken(email);

    return ResponseCookie.from("accessToken", token)
            .httpOnly(true)
            .secure(cookieSecure)
            .path("/")
            .maxAge(Duration.ofHours(24))
            .sameSite(cookieSameSite)
            .build();
}

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @RequestBody RegisterRequestDTO request) {

        try {
            User user = userService.registerUser(request);

            ResponseCookie cookie =
                    createAuthCookie(user.getEmail());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .header(HttpHeaders.SET_COOKIE,
                            cookie.toString())
                    .body(Map.of(
                            "message", "Registration successful!",
                            "id", user.getId(),
                            "name", user.getName(),
                            "email", user.getEmail(),
                            "contactNumber", user.getContactNumber()
                    ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody LoginRequestDTO request) {

        try {
            User user = userService.loginUser(request);

            ResponseCookie cookie =
                    createAuthCookie(user.getEmail());

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE,
                            cookie.toString())
                    .body(Map.of(
                            "message", "Login successful!",
                            "id", user.getId(),
                            "name", user.getName(),
                            "email", user.getEmail(),
                            "contactNumber", user.getContactNumber()
                    ));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message", "Invalid email or password!"
                    ));
        }
    }

    @GetMapping("/me")
public ResponseEntity<?> getCurrentUser(
        @CookieValue(
                value = "accessToken",
                required = false
        ) String token) {

    if (token == null || !jwtService.isTokenValid(token)) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Not logged in!"));
    }

    try {
        String email = jwtService.extractEmail(token);
        User user = userService.getUserByEmail(email);

        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "contactNumber", user.getContactNumber()
        ));

    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid session!"));
    }
}


@PostMapping("/logout")
public ResponseEntity<?> logoutUser() {

    ResponseCookie cookie = ResponseCookie.from("accessToken", "")
            .httpOnly(true)
            .secure(cookieSecure)
            .path("/")
            .maxAge(0)
            .sameSite(cookieSameSite)
            .build();

    return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, cookie.toString())
            .body(Map.of("message", "Logout successful!"));
}

}
