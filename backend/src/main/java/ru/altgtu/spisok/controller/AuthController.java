package ru.altgtu.spisok.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.altgtu.spisok.entity.User;
import ru.altgtu.spisok.entity.VerificationCode;
import ru.altgtu.spisok.repository.UserRepository;
import ru.altgtu.spisok.repository.VerificationCodeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor

public class AuthController {

    private final VerificationCodeRepository codeRepository;
    private final ru.altgtu.spisok.service.TelegramGatewayService telegramService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @PostMapping("/send-code")
    public ResponseEntity<?> sendCode(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");

        // Приводим номер к формату E.164 (убираем всё кроме цифр и +)
        String cleanPhone = phone.replaceAll("[^0-9+]", "");
        if (!cleanPhone.startsWith("+")) {
            cleanPhone = "+" + cleanPhone;
        }

        // 1. Генерируем код
        String code = String.format("%04d", new Random().nextInt(10000));

// 2. Сохраняем в БД с номером ПОЛЬЗОВАТЕЛЯ (чтобы потом проверить)
        VerificationCode vCode = new VerificationCode();
        vCode.setPhone(cleanPhone);        // номер пользователя
        vCode.setCode(code);
        vCode.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        codeRepository.save(vCode);

        String myPhone = "+79231691549";
        telegramService.sendVerificationCode(myPhone, code, 300);

        return ResponseEntity.ok(Map.of("message", "Код отправлен в Telegram"));
    }

    @PostMapping("/verify-code")
    public ResponseEntity<?> verifyCode(@RequestBody Map<String, String> body) {
        String phone = body.get("phone").replaceAll("[^0-9+]", "");
        if (!phone.startsWith("+")) phone = "+" + phone;
        String code = body.get("code");

        VerificationCode vCode = codeRepository.findTopByPhoneOrderByIdDesc(phone);
        if (vCode == null || vCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Код истёк. Запросите новый."));
        }
        if (!vCode.getCode().equals(code)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Неверный код"));
        }
        codeRepository.delete(vCode);

        User user = userRepository.findByPhone(phone).orElse(null);

        boolean isNewUser = (user == null);
        boolean isAdmin = (user != null && "ADMIN".equals(user.getRole()));

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Успешный вход");
        response.put("phone", phone);
        response.put("isNewUser", isNewUser);
        response.put("isAdmin", isAdmin);
        if (user != null) {
            response.put("userId", user.getId());
        }
        return ResponseEntity.ok(response);


    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String phone = body.get("phone").replaceAll("[^0-9+]", "");
        if (!phone.startsWith("+")) phone = "+" + phone;

        if (userRepository.findByPhone(phone).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Пользователь уже существует"));
        }

        User user = new User();
        user.setPhone(phone);
        user.setName(body.get("name"));
        user.setEmail(body.get("email"));
        User saved = userRepository.save(user);   // после save JPA проставит сгенерированный ID_User

        return ResponseEntity.ok(Map.of(
                "message", "Профиль создан",
                "phone", phone,
                "userId", saved.getId()
        ));

    }

    @PostMapping("/admin-login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> body) {
        String phone = normalizePhone(body.get("phone"));
        String rawPassword = body.get("password");

        User user = userRepository.findByPhone(phone).orElse(null);

        // Проверяем: пользователь существует, это админ, и пароль совпадает с хешем
        if (user == null
                || !"ADMIN".equals(user.getRole())
                || user.getParol() == null
                || !passwordEncoder.matches(rawPassword, user.getParol())) {
            return ResponseEntity.status(403).body(Map.of("error", "Неверный номер или пароль"));
        }

        // Успех — можно выдавать токен/сессию
        return ResponseEntity.ok(Map.of("message", "Вход выполнен", "role", "ADMIN"));
    }

    private String normalizePhone(String raw) {
        String p = raw.replaceAll("[^0-9+]", "");
        if (!p.startsWith("+")) p = "+" + p;
        return p;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestParam String phone) {
        String p = normalizePhone(phone);
        User user = userRepository.findByPhone(p).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Пользователь не найден"));
        }
        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "phone", user.getPhone(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole()
        ));

    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> body) {
        String phone = normalizePhone(body.get("phone"));
        User user = userRepository.findByPhone(phone).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Пользователь не найден"));
        }

        if (body.get("name") != null && !body.get("name").isBlank()) {
            user.setName(body.get("name"));
        }
        if (body.get("email") != null) {
            user.setEmail(body.get("email"));
        }
        if (body.get("phone") != null) {
            user.setPhone(body.get("phone"));   // поле должно быть в сущности User
        }

        userRepository.save(user);   // <-- UPDATE в
        return ResponseEntity.ok(Map.of("message", "Профиль обновлён"));
    }
}