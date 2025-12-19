package cl.duoc.ms_res.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.List;

@Configuration
@EnableConfigurationProperties(JwtAuthProperties.class)
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public JwtAuthFilter jwtAuthFilter(JwtAuthProperties props) {
        return new JwtAuthFilter(props); // ya inicializa RemoteJWKSet + cache
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthProperties props) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Swagger / health
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/actuator/health"
                        ).permitAll()

                        // RESULTS: CRUD solo ADMIN
                        .requestMatchers(HttpMethod.POST,   "/results/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/results/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,  "/results/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/results/**").hasRole("ADMIN")

                        // RESULTS: lectura para TECH (y ADMIN también, recomendado)
                        .requestMatchers(HttpMethod.GET, "/results/**").hasAnyRole("ADMIN", "LAB_TECH")

                        // todo lo demás requiere auth
                        .anyRequest().authenticated()
                )
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(new Json401EntryPoint())
                        .accessDeniedHandler(new Json403AccessDeniedHandler())
                )
                .addFilterBefore(new JwtAuthFilter(props), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        logger.debug("Configurando CORS.");
        var cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        cfg.setAllowedMethods(List.of("GET","POST","PUT","DELETE","PATCH","OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization","Content-Type","Accept"));
        cfg.setAllowCredentials(true);

        var source = new UrlBasedCorsConfigurationSource(new PathPatternParser());
        source.registerCorsConfiguration("/v3/api-docs/**", cfg);
        source.registerCorsConfiguration("/swagger-ui/**", cfg);
        source.registerCorsConfiguration("/**", cfg);
        logger.debug("CORS configurado.");
        return source;
    }
}
