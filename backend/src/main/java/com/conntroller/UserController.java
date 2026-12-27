package com.conntroller;

import com.pojo.Result;
import com.pojo.User;
import com.service.TokenService;
import com.service.UserService;
import com.utils.AuthContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public Result register(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String password = (String) body.get("password");
        String name = (String) body.get("name");
        String phone = (String) body.get("phone");

        if (!StringUtils.hasLength(username) || !StringUtils.hasLength(password) || !StringUtils.hasLength(name)) {
            return Result.error("账号、密码、姓名不能为空");
        }
        if (userService.findByUsername(username) != null) {
            return Result.error("用户名已存在");
        }
        // 注册仅允许患者，忽略前端传入的角色，防止越权注册医生/管理员
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(name);
        user.setPhone(phone);
        user.setRole("PATIENT");
        userService.insert(user);
        return Result.success("注册成功");
    }

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String password = (String) body.get("password");
        String role = (String) body.get("role");

        User user = userService.findByUsername(username);
        if (user == null || password == null || !passwordEncoder.matches(password, user.getPassword())) {
            return Result.error("用户名或密码错误");
        }
        // 登录页选择的角色必须与账号真实角色一致
        if (StringUtils.hasLength(role) && !role.equals(user.getRole())) {
            return Result.error("所选角色与账号身份不符");
        }

        Map<String, Object> loginInfo = new HashMap<>();
        loginInfo.put("id", user.getId());
        loginInfo.put("username", user.getUsername());
        loginInfo.put("role", user.getRole());
        String token = tokenService.issue(loginInfo);

        // 登录返回真实 role，不信任前端传入的角色
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("role", user.getRole());
        data.put("name", user.getName());
        data.put("username", user.getUsername());
        return Result.success(data);
    }

    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            tokenService.revoke(auth.substring(7));
        }
        return Result.success("退出成功");
    }

    // 挂失：一次作废该账号所有设备上的登录凭证，其它终端上的旧手环立即失效
    @PostMapping("/revoke-all")
    public Result revokeAll() {
        Integer userId = AuthContext.getUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        tokenService.revokeAll(userId);
        return Result.success("已作废该账号全部登录凭证，请重新登录");
    }
}