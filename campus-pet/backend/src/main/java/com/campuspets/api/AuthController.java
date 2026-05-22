package com.campuspets.api;

import com.campuspets.domain.User;
import com.campuspets.domain.UserRole;
import com.campuspets.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class AuthController {
    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ApiResponse<User> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            return ApiResponse.fail("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(request.password());
        user.setRealName(request.realName());
        user.setCollege(request.college());
        user.setGrade(request.grade());
        user.setPhone(request.phone());
        user.setRole(UserRole.STUDENT);
        return ApiResponse.ok(userRepository.save(user));
    }

    @PostMapping("/login")
    public ApiResponse<User> login(@RequestBody LoginRequest request) {
        return userRepository.findByUsername(request.username())
            .filter(User::isEnabled)
            .filter(user -> user.getPassword().equals(request.password()))
            .map(ApiResponse::ok)
            .orElse(ApiResponse.fail("账号或密码错误"));
    }

    public record RegisterRequest(String username, String password, String realName, String college, String grade, String phone) {
    }

    public record LoginRequest(String username, String password) {
    }
}
