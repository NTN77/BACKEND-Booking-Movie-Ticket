package com.intership.Authentication_Service.Configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    @Value("${jwt.SIGN_KEY}")
    private String SIGN_KEY;

    @Autowired
    CustomerJWTVerify customerJWTVerify;
    private final String[] PUBLIC_METHOD_POST = {"/auth/login" ,"/auth/createUser"};
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, PUBLIC_METHOD_POST)
                .permitAll()
                .anyRequest().authenticated());
        httpSecurity.oauth2ResourceServer(
                oauth2 -> oauth2.jwt(jwtConfigurer ->
                        jwtConfigurer.decoder(customerJWTVerify)
                                .jwtAuthenticationConverter(jwtAuthenticationConverter()))
        );
        httpSecurity.csrf(AbstractHttpConfigurer::disable);
        return httpSecurity.build();
    }
    //Lấy role
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter(){
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        //        Bạn custom lại cách convert từ JWT sang GrantedAuthority.
//        JwtGrantedAuthoritiesConverter mặc định sẽ lấy claim scope hoặc scp trong token để map thành quyền.
//        setAuthorityPrefix("") xoá prefix mặc định SCOPE_ → nghĩa là nếu scope trong token là "read", thì GrantedAuthority sẽ là "read" thay vì "SCOPE_read"
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            JwtGrantedAuthoritiesConverter defaultConverter  = new JwtGrantedAuthoritiesConverter();
            defaultConverter.setAuthorityPrefix("");
            //Lấy quyền mặc định ở SCOPE
            var authenties =defaultConverter.convert(jwt);
            //Lấy role từ claim role
            // Vì role là 1 user có thể chứa nhieeuf role nên trong khi lấy sẽ có nhiều ROle VD: admin user
            String role =jwt.getClaimAsString("ROLE");
            if(role!= null){
                String[] roles = role.split(" ");
                for(String s : roles){
                    authenties.add(new SimpleGrantedAuthority(s.toUpperCase()));
                }
            }

            return authenties;
        });
        return jwtAuthenticationConverter;

    }
//        @Bean
//        JwtDecoder jwtDecoder() {
//        SecretKeySpec spec =new SecretKeySpec(SIGN_KEY.getBytes(),"HS512");
//        return NimbusJwtDecoder.withSecretKey(spec)
//                .macAlgorithm(MacAlgorithm.HS512)
//                .build();
//    }
}
