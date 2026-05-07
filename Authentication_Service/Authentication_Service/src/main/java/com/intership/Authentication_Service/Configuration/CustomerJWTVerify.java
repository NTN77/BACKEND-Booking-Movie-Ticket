package com.intership.Authentication_Service.Configuration;

import com.intership.Authentication_Service.DTO.Request.IntrospectRequest;
import com.intership.Authentication_Service.Service.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import org.apache.http.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.spec.SecretKeySpec;
import java.util.Objects;


@Component
public class CustomerJWTVerify implements JwtDecoder {
    @Value("${jwt.SIGN_KEY}")
    private String SIGN_KEY ;

    @Autowired
    AuthenticationService authenticationService;

    private NimbusJwtDecoder nimbusJwtDecoder = null;


    @Override
    public Jwt decode(String token) throws JwtException {
            try{
                var response = authenticationService.introspect(IntrospectRequest.builder().token(token).build());
                if(!response.isValid()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token not found!");
            }catch (ParseException e){
                throw new RuntimeException(e);
            }
            if(Objects.isNull(nimbusJwtDecoder)) {
                SecretKeySpec spec = new SecretKeySpec(SIGN_KEY.getBytes(),"HS512");
                nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(spec)
                        .macAlgorithm(MacAlgorithm.HS512)
                        .build();
            }
        return nimbusJwtDecoder.decode(token);
    }
}
