package com.pucetec.roles.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { auth ->
                auth.requestMatchers(HttpMethod.GET, "/parking-spaces/available").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/parking-spaces").hasRole("ADMIN")
                auth.requestMatchers(HttpMethod.POST, "/tickets/**").hasAnyRole("USER", "USERS")
                auth.anyRequest().authenticated()
            }
            .oauth2ResourceServer { oauth2 -> 
                oauth2.jwt { jwt -> jwt.jwtAuthenticationConverter(cognitoGroupsConverter()) }
            }
        return http.build()
    }

    private fun cognitoGroupsConverter(): JwtAuthenticationConverter {
        val converter = JwtAuthenticationConverter()
        converter.setJwtGrantedAuthoritiesConverter { jwt ->
            println("=== JWT CLAIMS Recibidos ===")
            println(jwt.claims)
            val groups = jwt.getClaimAsStringList("cognito:groups") ?: emptyList()
            println("Grupos encontrados en el token: $groups")
            groups.map { SimpleGrantedAuthority("ROLE_${it.uppercase()}") }
        }
        return converter
    }
}
