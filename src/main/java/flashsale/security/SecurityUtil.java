package flashsale.security;

import flashsale.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {
    @Autowired
    private PasswordEncoder encoder;

    public String getHash(String plainPassword) {
        return this.encoder.encode(plainPassword);
    }

}
