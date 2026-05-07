package com.intership.Authentication_Service.Controller;

import com.intership.Authentication_Service.DTO.Request.IntrospectRequest;
import com.intership.Authentication_Service.DTO.Request.LoginRequest;
import com.intership.Authentication_Service.DTO.Request.LogoutRequest;
import com.intership.Authentication_Service.DTO.Request.SignInRequest;
import com.intership.Authentication_Service.DTO.Response.APIResponse;
import com.intership.Authentication_Service.DTO.Response.AuthenticationResponse;
import com.intership.Authentication_Service.DTO.Response.IntrospectResponse;
import com.intership.Authentication_Service.DTO.Response.UserResponse;
import com.intership.Authentication_Service.Service.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@Slf4j
@RequestMapping("/auth")
public class AuthenticationController {
    @Autowired
    AuthenticationService authenticationService;

    @PostMapping("/createUser")
    public APIResponse<AuthenticationResponse> createUser(@RequestBody SignInRequest request){
        APIResponse<AuthenticationResponse> response = authenticationService.createUser(request);
        return response;
    }
    @PostMapping("/login")
    public APIResponse<AuthenticationResponse> login(@RequestBody LoginRequest request){
            APIResponse<AuthenticationResponse> authenticationResponse = authenticationService.login(request);
            return authenticationResponse;
    }
    @PostAuthorize("hasRole('ADMIN')")
    @GetMapping("/getInfo")
    public ResponseEntity<?> me(@AuthenticationPrincipal Jwt jwt ) {
        var context = SecurityContextHolder.getContext();
        //Cách lấy name trong authenticaion bằng securityContextHolder
        String name = context.getAuthentication().getName();
        //Cách lấy role
        var roles = context.getAuthentication().getAuthorities();
        System.out.println("Role: "+roles );


        return ResponseEntity.ok("User: " + name + ", Roles: " + roles);
    }
    //Kiểm tra các ROLE đã được tách ra để kiểm tra chưa
    @GetMapping
    public APIResponse<UserResponse> getUser(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("username: {}",authentication.getName());
        authentication.getAuthorities().forEach(grantedAuthority -> log.info(grantedAuthority.getAuthority()));

        return APIResponse.<UserResponse>builder()
                .build();
    }
//Hàm kiểm tra tất cả token khi qua service
    @GetMapping("/introspect")
    public ResponseEntity<IntrospectResponse> verifyToken(HttpServletRequest request) throws ParseException {
        IntrospectResponse response = authenticationService.introspectService(request);
        return ResponseEntity.ok(response);
    }

    //Hàm logout
    @PostMapping("/logOut")
    public void logOut(@RequestBody LogoutRequest request) throws ParseException, JOSEException {
        authenticationService.logOut(request);
    }
    //Hàm logout cho ngay token đang dùng
    @GetMapping("/logOutThis")
    public void logOut() throws ParseException, JOSEException {
        authenticationService.logOutThis();
    }

    //Hàm refreshToken
    @PostMapping("/refreshToken")
    public ResponseEntity<APIResponse<AuthenticationResponse>> refreshToken(@RequestBody IntrospectRequest request){
        try {
            AuthenticationResponse response = authenticationService.refreshToken(request);
            return ResponseEntity.ok(APIResponse.<AuthenticationResponse>builder()
                            .result(response)
                    .build());
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<AuthenticationResponse>builder()
                            .message(e.getMessage())
                            .build());
        }
    }

}
