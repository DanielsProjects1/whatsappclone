package com.example.WhatsAppClone.interceptor;

import com.example.WhatsAppClone.entity.User;
import com.example.WhatsAppClone.repo.UserRepository;
import com.example.WhatsAppClone.user.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSynchronizer {
    private final UserRepository userRepo;
    private final UserMapper userMapper;

    public void synchronizeWithIdp(Jwt token) {
        log.info("Synchronizing user with Idp");

        getUserEmail(token).ifPresent(u -> {
            log.info("Synchronizing user associated with the email {}", u);
            Optional<User> optUser = userRepo.findByEmail(u);
            User user = userMapper.fromTokenAttributes(token.getClaims());
            optUser.ifPresent(value -> user.setId(optUser.get().getId()));
            userRepo.save(user);
        });
    }

    private Optional<String> getUserEmail(Jwt token) {
        Map<String, Object> attributes = token.getClaims();
        if (attributes.containsKey("email")) {
            return Optional.of(attributes.get("email").toString());
        }
        return Optional.empty();
    }
}
