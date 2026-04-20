package flashsale.service;

import flashsale.dto.request.UserRequest;
import flashsale.dto.response.UserResponse;
import flashsale.entity.Otp;
import flashsale.entity.User;
import flashsale.enums.UserStatus;
import flashsale.exception.BusinessException;
import flashsale.mapper.UserMapper;
import flashsale.outbox.payload.OtpEventPayload;
import flashsale.outbox.service.OutboxService;
import flashsale.repository.OtpRepository;
import flashsale.repository.UserRepository;
import flashsale.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final OutboxService outboxService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public UserResponse register(UserRequest request) {
        if (userRepository.existsByIdentifier(request.getIdentifier())) {
            throw new BusinessException("User already exists", "USER_ALREADY_EXISTS");
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(UserStatus.ACTIVE);
        user.setVerified(false);
        user.setBalance(BigDecimal.ZERO);
        userRepository.save(user);

        String code = generateSecureOtp();
        saveAndQueueOtp(user.getIdentifier(), code);

        log.info("Successfully registered user: {}", user.getIdentifier());
        return userMapper.toResponse(user);
    }

    @Transactional
    public void verifyOtp(String identifier, String code) {
        Otp otp = otpRepository.findTopByTargetAndUsedFalseAndExpiredAtAfterOrderByCreatedAtDesc(
                        identifier, LocalDateTime.now())
                .orElseThrow(() -> new BusinessException("OTP is invalid or expired", "OTP_INVALID_OR_EXPIRED"));

        if (!otp.getCode().equals(code)) {
            throw new BusinessException("Incorrect OTP code", "INCORRECT_OTP");
        }

        otp.setUsed(true);
        otpRepository.save(otp);

        User user = userRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND"));
        user.setVerified(true);
        userRepository.save(user);
    }

    public void resendOtp(String identifier) {

        User user = userRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND"));

        String code = generateSecureOtp();

        saveAndQueueOtp(identifier, code);
    }

    public String login(String identifier, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, password)
        );

        User user = userRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND"));

        if (!user.isVerified()) {
            throw new BusinessException("Please verify your account first", "USER_NOT_VERIFIED");
        }

        return jwtService.generateToken(user);
    }

    private void saveAndQueueOtp(String target, String code) {
        Otp otp = Otp.builder()
                .target(target)
                .code(code)
                .expiredAt(LocalDateTime.now().plusMinutes(5))
                .used(false)
                .build();
        otpRepository.save(otp);

        outboxService.saveEvent("SEND_OTP", new OtpEventPayload(target, code));
    }

    private String generateSecureOtp() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void logout(String token) {

        long remainingTime = jwtService.getRemainingExpiration(token);

        redisTemplate.opsForValue().set(
                "blacklist:" + token,
                "1",
                Duration.ofMillis(remainingTime)
        );
    }
}