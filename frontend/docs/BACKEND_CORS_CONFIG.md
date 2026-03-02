# 后端 CORS 配置指南

## 问题说明

当前错误：
```
Access to XMLHttpRequest at 'http://localhost:8080/api/auth/google' from origin 'http://localhost:3000' has been blocked by CORS policy: Response to preflight request doesn't pass access control check: The value of the 'Access-Control-Allow-Origin' header in the response must not be the wildcard '*' when the request's credentials mode is 'include'.
```

**原因**：当前端使用 `withCredentials: true` 时，后端必须明确指定允许的源（origin），不能使用通配符 `*`。

## 解决方案

根据不同的后端框架，需要按以下方式配置CORS：

---

## 1. Node.js + Express

### 安装 cors 包
```bash
npm install cors
```

### 正确配置
```javascript
const express = require('express');
const cors = require('cors');

const app = express();

// 正确的 CORS 配置
app.use(cors({
  origin: 'http://localhost:3000',  // 必须指定具体域名，不能是 '*'
  credentials: true,                  // 允许携带 cookie
  methods: ['GET', 'POST', 'PUT', 'DELETE', 'OPTIONS'],
  allowedHeaders: ['Content-Type', 'Authorization', 'X-Update-Token-Expiry'],
  exposedHeaders: ['Set-Cookie']
}));

// 或者支持多个域名
app.use(cors({
  origin: [
    'http://localhost:3000',
    'http://localhost:5173',
    'https://your-production-domain.com'
  ],
  credentials: true
}));

// 或者使用函数动态验证
app.use(cors({
  origin: function (origin, callback) {
    const allowedOrigins = [
      'http://localhost:3000',
      'http://localhost:5173'
    ];
    
    // 允许没有 origin 的请求（如移动端、postman等）
    if (!origin) return callback(null, true);
);
    
    if (allowedOrigins.indexOf(origin) !== -1) {
      callback(null, true);
    } else {
      callback(new Error('不允许的CORS请求'));
    }
  },
  credentials: true
}));

// 设置 HttpOnly Cookie 的中间件示例
app.use((req, res, next) => {
  // 在响应中设置 cookie
  res.setCookie = function(name, value, options = {}) {
    const defaults = {
      httpOnly: true,
      secure: process.env.NODE_ENV === 'production',
      sameSite: 'strict',
      maxAge: 3600000, // 3600 秒
      path: '/'
    };
    return this.cookie(name, value, { ...defaults, ...options });
  };
  next();
});

// 登录接口示例
app.post('/api/auth/login', (req, res) => {
  const { username, password } = req.body;
  
  // 验证用户...
  
  // 生成 token
  const token = generateToken({ username });
  
  // 设置 HttpOnly Cookie
  res.setCookie('smart_serve_token', token);
  
  // 返回用户信息
  res.json({
    code: 200,
    message: '登录成功',
    username: username,
    email: 'user@example.com'
  });
});

// 刷新 token 接口（更新有效期）
app.post('/api/auth/refresh', (req, res) => {
  const token = req.cookies.smart_serve_token;
  
  if (!token) {
    return res.status(401).json({ error: '未登录' });
  }
  
  // 验证 token
  try {
    const decoded = verifyToken(token);
    
    // 重新设置 cookie，更新有效期
    res.setCookie('smart_serve_token', token);
    
    res.json({
      code: 200,
      message: 'Token 已刷新'
    });
  } catch (error) {
    res.status(401).json({ error: 'Token 无效' });
  }
});

app.listen(8080, () => {
  console.log('服务器运行在 http://localhost:8080');
});
```

---

## 2. Spring Boot (Java)

### application.properties 或 application.yml
```properties
# application.properties
server.port=8080

# 允许的源
spring.web.cors.allowed-origins=http://localhost:3000,http://localhost:5173

# 允许携带凭证
spring.web.cors.allow-credentials=true

# 允许的方法
spring.web.cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS

# 允许的请求头
spring.web.cors.allowed-headers=Content-Type,Authorization,X-Update-Token-Expiry

# 暴露的响应头
spring.web.cors.exposed-headers=Set-Cookie
```

### 或使用 @CrossOrigin 注解
```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @CrossOrigin(
        origins = {"http://localhost:3000", "http://localhost:5173"},
        allowCredentials = "true",
        exposedHeaders = "Set-Cookie"
    )
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // 登录逻辑
        
        // 设置 HttpOnly Cookie
        ResponseCookie cookie = ResponseCookie.from("smart_serve_token", token)
            .httpOnly(true)
            .secure(false) // 生产环境设为 true
            .sameSite("Strict")
            .maxAge(Duration.ofHours(1))
            .path("/")
            .build();
        
        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, cookie.toString())
            .body(new LoginResponse(username, email));
    }
}
```

### 或使用全局 CORS 配置
```java
@Configuration
public class CorsConfig {
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // 必须指定具体域名，不能是 "*"
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",
            "http://localhost:5173"
        ));
        
        configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));
        
        configuration.setAllowedHeaders(Arrays.asList(
            "Content-Type", "Authorization", "X-Update-Token-Expiry"
        ));
        
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(Arrays.asList("Set-Cookie"));
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

---

## 3. Django (Python)

### settings.py
```python
INSTALLED_APPS = [
    # ...
    'corsheaders',
]

MIDDLEWARE = [
    'corsheaders.middleware.CorsMiddleware',
    # ...
]

# CORS 配置
CORS_ALLOWED_ORIGINS = [
    "http://localhost:3000",
    "http://localhost:5173",
]

CORS_ALLOW_CREDENTIALS = True

CORS_ALLOWED_HEADERS = [
    "Content-Type",
    "Authorization",
    "X-Update-Token-Expiry",
]

CORS_EXPOSE_HEADERS = [
    "Set-Cookie",
]

CSRF_TRUSTED_ORIGINS = [
    "http://localhost:3000",
    "http://localhost:5173",
]
```

### 视图示例
```python
from django.http import JsonResponse
from django.views.decorators.csrf import csrf_exempt
from django.views.decorators.http import require_http_methods

@csrf_exempt
@require_http_methods(["POST"])
def login(request):
    import json
    data = json.loads(request.body)
    username = data.get('username')
    password = data.get('password')
    
    # 验证用户...
    
    # 生成 token
    token = generate_token({'username': username})
    
    # 设置 HttpOnly Cookie
    response = JsonResponse({
        'code': 200,
        'message': '登录成功',
        'username': username,
        'email': 'user@example.com'
    })
    
    response.set_cookie(
        'smart_serve_token',
        token,
        max_age=3600,  # 3600 秒
        httponly=True,
        secure=False,  # 生产环境设为 True
        samesite='Strict',
        path='/'
    )
    
    return response
```

---

## 4. Go (Gin 框架)

```go
package main

import (
    "github.com/gin-contrib/cors"
    "github.com/gin-gonic/gin"
    "net/http"
)

func main() {
    r := gin.Default()
    
    // CORS 中间件
    r.Use(cors.New(cors.Config{
        AllowOrigins:     []string{"http://localhost:3000", "http://localhost:5173"}, // 不能是 "*"
        AllowMethods:     []string{"GET", "POST", "PUT", "DELETE", "OPTIONS"},
        AllowHeaders:     []string{"Content-Type", "Authorization", "X-Update-Token-Expiry"},
        ExposeHeaders:    []string{"Set-Cookie"},
        AllowCredentials: true,
    }))
    
    r.POST("/api/auth/login", func(c *gin.Context) {
        var req struct {
            Username string `json:"username"`
            Password string `json:"password"`
        }
        
        if err := c.ShouldBindJSON(&req); err != nil {
            c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
            return
        }
        
        // 验证用户...
        
        // 生成 token
        token := generateToken(req.Username)
        
        // 设置 HttpOnly Cookie
        c.SetCookie(
            "smart_serve_token",
            token,
            3600,      // max age in seconds
            "/",        // path
            "",         // domain
            false,      // secure (生产环境设为 true)
            true,       // httpOnly
        )
        
        c.JSON(http.StatusOK, gin.H{
            "code":     200,
            "message":  "登录成功",
            "username": req.Username,
            "email":    "user@example.com",
        })
    })
    
    r.Run(":8080")
}
```

---

## 验证配置是否正确

### 1. 检查响应头
使用浏览器开发者工具或 curl 检查响应头：

```bash
curl -i -X OPTIONS http://localhost:8080/api/auth/login \
  -H "Origin: http://localhost:3000" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Content-Type"
```

应该看到：
```
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Credentials: true
Access-Control-Allow-Methods: POST, GET, OPTIONS
Access-Control-Allow-Headers: Content-Type, Authorization, X-Update-Token-Expiry
```

**注意**：`Access-Control-Allow-Origin` 必须是具体的域名，不能是 `*`。

### 2. 检查 cookie 是否正确设置
登录后，在浏览器开发者工具的 Application 面板中查看 Cookies：
- Name: `smart_serve_token`
- HttpOnly: ✓ (应该是选中状态)
- Secure: 生产环境应该是 ✓
- SameSite: Strict 或 Lax
- Path: /

---

## 常见问题

### Q1: 为什么不能使用 `*`？
A: 当使用 `withCredentials: true` 时，浏览器要求服务器必须指定具体的源。这是为了安全性，防止潜在的 CSRF 攻击。

### Q2: 开发环境和生产环境如何配置不同？
A: 使用环境变量：
```javascript
const allowedOrigins = process.env.NODE_ENV === 'production' 
  ? ['https://your-domain.com']
  : ['http://localhost:3000', 'http://localhost:5173'];
```

### Q3: 多个前端域名如何处理？
A: 将所有域名添加到 `allowedOrigins` 数组中，或使用函数动态验证。

### Q4: 为什么 cookie 在浏览器中看不到？
A: 检查以下几点：
- `httpOnly: true` 是正常的，开发者工具应该能看到
- 确保域名和端口匹配
- 检查 `path` 和 `domain` 设置是否正确
- 如果是 HTTPS，确保 `secure: true`

---

## 快速检查清单

- [ ] 后端 CORS 配置中 `origin` 不是 `*`
- [ ] 后端设置了 `credentials: true`
- [ ] 前端 axios 设置了 `withCredentials: true`
- [ ] 后端正确设置 HttpOnly Cookie
- [ ] Cookie 的 `sameSite` 属性已设置
- [ ] 生产环境使用 HTTPS 并设置 `secure: true`
- [ ] 前端和后端域名/端口匹配