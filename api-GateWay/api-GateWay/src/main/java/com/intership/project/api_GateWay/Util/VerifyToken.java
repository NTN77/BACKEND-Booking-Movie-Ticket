package com.intership.project.api_GateWay.Util;

import com.intership.project.api_GateWay.DTO.Request.IntrospectRequest;
import com.intership.project.api_GateWay.DTO.Response.IntrospectResponse;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Service
public class VerifyToken {
    @Value("${jwt.SIGN_KEY}")
    private String SIGN_KEY;

    public IntrospectResponse introspect(IntrospectRequest request){
        var token = request.getToken();
        try {
            verify(token);
        }catch (Exception e){
            return IntrospectResponse.builder()
                    .valid(false)
                    .build();
        }
        return IntrospectResponse.builder()
                .valid(true)
                .build();

    }
    public SignedJWT verify(String token) throws JOSEException, ParseException {
        JWSVerifier verifier = new MACVerifier(SIGN_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);
        Date expityTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        var veififed = signedJWT.verify(verifier);
        if(!(veififed && expityTime.after(new Date()))){
            throw new RuntimeException(String.valueOf(HttpStatus.UNAUTHORIZED));
        }
        return signedJWT;

    }
}
