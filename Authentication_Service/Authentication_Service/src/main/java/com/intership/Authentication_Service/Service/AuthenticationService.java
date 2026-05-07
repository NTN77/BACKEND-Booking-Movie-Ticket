package com.intership.Authentication_Service.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intership.Authentication_Service.DTO.Request.*;
import com.intership.Authentication_Service.DTO.Response.APIResponse;
import com.intership.Authentication_Service.DTO.Response.AuthenticationResponse;
import com.intership.Authentication_Service.DTO.Response.IntrospectResponse;
import com.intership.Authentication_Service.Model.TokenLogOut;
import com.intership.Authentication_Service.Repository.InvalidateTokenRepo;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AuthenticationService {
    @Autowired
    JwtUtil jwtUtil;

    @Value("${jwt.SIGN_KEY}")
    private String SIGN_KEY;

    @Autowired
    InvalidateTokenRepo invalidateTokenRepo;
    private static final String USER_SERVICE = "http://user-service";
    @Autowired
    private RestTemplate restTemplate;

    public APIResponse<AuthenticationResponse> createUser(SignInRequest request) {
        try {

            ResponseEntity<APIResponse> response = restTemplate.postForEntity(USER_SERVICE + "/user/addUser",
                    request,
                    APIResponse.class);
            APIResponse raw = response.getBody();
            ObjectMapper mapper = new ObjectMapper();
            UserRequest user = mapper.convertValue(raw.getResult(), UserRequest.class);
            String token = jwtUtil.generateToken(user.getEmail(), user.getName(), user.getRole());
            AuthenticationResponse response1 = AuthenticationResponse.builder()
                    .authentication(true)
                    .token(token)
                    .userResponse(UserRequest.builder()
                            .id(user.getId())
                            .email(user.getEmail())
                            .name(user.getName())
                            .role(user.getRole())
                            .build())
                    .build();
            return APIResponse.<AuthenticationResponse>builder()
                    .result(response1)
                    .build();

        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            // bắt lỗi và vẫn trả về APIResponse => lấy body JSON parse lại
            String errorBody = ex.getResponseBodyAsString();
            try {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readValue(errorBody, new TypeReference<APIResponse<AuthenticationResponse>>() {
                });
            } catch (Exception e) {
                throw new RuntimeException("Cannot parse error response: " + errorBody);
            }
        }
    }

    public APIResponse<AuthenticationResponse> login(LoginRequest request) {
        try {

            ResponseEntity<APIResponse> response = restTemplate.postForEntity(USER_SERVICE + "/user/login",
                    request,
                    APIResponse.class
            );
            APIResponse raw = response.getBody();
            ObjectMapper mapper = new ObjectMapper();
            UserRequest user = mapper.convertValue(raw.getResult(), UserRequest.class);
            String token = jwtUtil.generateToken(user.getEmail(), user.getName(), user.getRole());
            AuthenticationResponse result = AuthenticationResponse.builder()
                    .authentication(true)
                    .token(token)
                    .userResponse(UserRequest.builder()
                            .id(user.getId())
                            .email(user.getEmail())
                            .name(user.getName())
                            .role(user.getRole())
                            .build())
                    .build();
            return APIResponse.<AuthenticationResponse>builder()
                    .result(result)
                    .build();

        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            // bắt lỗi và vẫn trả về APIResponse => lấy body JSON parse lại
            String errorBody = ex.getResponseBodyAsString();
            try {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readValue(errorBody, new TypeReference<APIResponse<AuthenticationResponse>>() {
                });
            } catch (Exception e) {
                throw new RuntimeException("Cannot parse error response: " + errorBody);
            }
        }
    }

    //Xem quyền của user
    public void getInfoRole() {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();
        var roles = context.getAuthentication().getAuthorities();
        System.out.println("Name: " + name + "|| " + "roles: " + roles);
    }

    //Verify token
    public IntrospectResponse introspect(IntrospectRequest request) {
        var token = request.getToken();

        try {
            verify(token);

            return IntrospectResponse.builder()
                    .valid(true)
                    .build();
        } catch (Exception e) {
            return IntrospectResponse.builder()
                    .valid(false)
                    .build();
        }
    }

    //Phương thức verify cho các service (Không cần verify nữa vì đã cso security trong service)
    public IntrospectResponse introspectService(HttpServletRequest request) throws ParseException {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // bỏ chữ "Bearer "
        }
        SignedJWT signedJWT = SignedJWT.parse(token);
        JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
        // Lấy claim "ROLE" trong token để trả về service khi service cần verify token
        String roleString = claims.getStringClaim("ROLE");
        Set<String> roles = Arrays.stream(roleString.split(" "))
                .collect(Collectors.toSet());
        try {
//            verify(token);
            return IntrospectResponse.builder()
                    .valid(true)
                    .roles(roles)
                    .build();
        } catch (Exception e) {
            return IntrospectResponse.builder()
                    .valid(false)
                    .build();
        }
    }


    public SignedJWT verify(String token) throws JOSEException, ParseException {
        JWSVerifier verifier = new MACVerifier(SIGN_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);
        Date expityTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        UUID jit = UUID.fromString(signedJWT.getJWTClaimsSet().getJWTID());
        var veififed = signedJWT.verify(verifier);
        if (!(veififed && expityTime.after(new Date()))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token not found!");
        }
        if(invalidateTokenRepo.existsTokenLogOutByTokenId(jit))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token not found!");
        return signedJWT;

    }

    //kiểm tra token logout
    public void logOut(LogoutRequest request) throws ParseException, JOSEException {
        var signToken = verify(request.getToken());
        UUID jit = UUID.fromString(signToken.getJWTClaimsSet().getJWTID());
        Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();
        TokenLogOut tokenLogOut = TokenLogOut.builder()
                .tokenId(jit)
                .expiryDate(expiryTime)
                .createAt(LocalDateTime.now())
                .build();
        invalidateTokenRepo.save(tokenLogOut);

    }
    //Kiểm tra token ngay của token đang gửi bear
    public void logOutThis() throws ParseException, JOSEException {
        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                        .getRequest();
        String headerAuth = request.getHeader("Authorization");
        if (headerAuth != null && headerAuth.startsWith("Bearer ")) {
            String token = headerAuth.substring(7); // cắt bỏ "Bearer "
            var signToken = verify(token);
            UUID jit = UUID.fromString(signToken.getJWTClaimsSet().getJWTID());
            Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();
            TokenLogOut tokenLogOut = TokenLogOut.builder()
                    .tokenId(jit)
                    .expiryDate(expiryTime)
                    .createAt(LocalDateTime.now())
                    .build();
            invalidateTokenRepo.save(tokenLogOut);
        }

    }

    //Xóa dữ liệu Invalidate mỗi ngày
    @Scheduled(cron = "0 45 16 * * ?")
    @Transactional
    public void cleanDataInvalidated() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(1);//dữ liệu cũ quá 1 ngày
        invalidateTokenRepo.deleteTokenLogOutByCreateAtAfter(cutoff);
        System.out.println("Dữ liệu đã bị xóa vào lúc: " + LocalDateTime.now());
    }

    //Refresh Token
    public AuthenticationResponse refreshToken(IntrospectRequest request) throws ParseException {
        var token = request.getToken();
        SignedJWT signedJWT = SignedJWT.parse(token);
        JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
        UUID jit = UUID.fromString(claimsSet.getJWTID());
        Date expiryTime = claimsSet.getExpirationTime();
        String email = claimsSet.getSubject();
        String userName = (String) claimsSet.getClaim("username");
        String role = (String) claimsSet.getClaim("ROLE");
        TokenLogOut tokenLogOut = TokenLogOut.builder()
                .tokenId(jit)
                .expiryDate(expiryTime)
                .createAt(LocalDateTime.now())
                .build();
        invalidateTokenRepo.save(tokenLogOut);
        String refreshToken = jwtUtil.generateToken(email,userName,role);
        return AuthenticationResponse.builder()
                .token(refreshToken)
                .authentication(true)
                .build();
    }
}

