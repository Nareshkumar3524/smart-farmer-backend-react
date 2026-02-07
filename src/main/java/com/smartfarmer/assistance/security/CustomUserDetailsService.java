package com.smartfarmer.assistance.security;

import com.smartfarmer.assistance.domain.User;
import com.smartfarmer.assistance.exception.ResourceNotFoundException;
import com.smartfarmer.assistance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            Long userId = Long.parseLong(username);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
            return CustomUserDetails.from(user);
        } catch (NumberFormatException e) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
    }
}
