package dev.willhub.hexagonal_architecture_template.domain.config;

import dev.willhub.hexagonal_architecture_template.domain.services.CustomUserDetails;
import dev.willhub.hexagonal_architecture_template.port.out.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {

    private final UsersRepository usersRepository;
    /**
     * Create a custom user details service
     * @return a custom user details service
     */
    @Bean
    public CustomUserDetails userDetailsService() {
        return new CustomUserDetails(usersRepository);
    }
    /**
     * Create a custom authentication provider
     * @return a custom authentication provider
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(new BCryptPasswordEncoder());
        return authProvider;
    }

    /**
     * Create an authentication manager
     * @param config the authentication configuration
     * @return an authentication manager
     * @throws Exception if an error occurs
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
