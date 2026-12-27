package com;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtTest {
    @Test
    public void testJwt() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", "1");
        claims.put("name", "John");
      String token= JWT.create().withClaim("user", claims)
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000*60*60))
                .sign(Algorithm.HMAC256("secret"));
        System.out.println(token);
    }
    @Test
    public void testJwta() {
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"+
        ".eyJ1c2VyIjp7Im5hbWUiOiJKb2huIiwiaWQiOiIxIn0sImV4cCI6MTc4OTMwNDIwNH0"+
                ".h_QydArmcdX5UKGcWdYPqJ7iPQomExdNXWEQJcxzHJI";
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256("secret")).build();
        DecodedJWT jwt = verifier.verify(token);
        Map<String, Object> user = jwt.getClaim("user").asMap();
        System.out.println(user.get("name"));
    }
}