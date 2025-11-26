package vn.edupiaclass.springlearning.aop;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.ObjectMapper;
import vn.edupiaclass.springlearning.entity.Idempotency;
import vn.edupiaclass.springlearning.exception.IdempotencyException;
import vn.edupiaclass.springlearning.repository.IdempotencyRepository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {

    private final IdempotencyRepository idempotencyRepository;

    private final ObjectMapper objectMapper;

    @Around("@annotation(vn.edupiaclass.springlearning.aop.Idempotent)")
    public Object handleIdempotency(ProceedingJoinPoint joinPoint) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String idempotencyKey = request.getHeader("idempotencyKey");

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new InvalidParameterException("Missing idempotency key");
        }

        String payload = extractRequestBody(joinPoint.getArgs());
        String requestHash = DigestUtils.sha256Hex(payload);

        Optional<Idempotency> existing = idempotencyRepository.findByIdempotencyKey(idempotencyKey);

        if (existing.isPresent()) {
            if (existing.get().getRequestHash().equals(requestHash)) {
                throw new IdempotencyException("Payload mismatch for existing idempotency key");
            }
            return ResponseEntity.ok().build();
        }

        Object result = joinPoint.proceed();
        Idempotency record = new Idempotency(UUID.randomUUID().toString(), idempotencyKey, requestHash, OffsetDateTime.now());
        idempotencyRepository.save(record);

        return result;
    }

    private String extractRequestBody(Object[] args) {
        try {
            for (Object arg : args) {
                if (arg != null && !(arg instanceof ServletRequest) && !(arg instanceof ServletResponse)) {
                    return objectMapper.writeValueAsString(arg);
                }
            }
            return "";
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize request body", e);
        }
    }

}
