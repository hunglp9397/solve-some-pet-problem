package vn.edupiaclass.springlearning.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edupiaclass.springlearning.aop.Idempotent;
import vn.edupiaclass.springlearning.dto.PaymentDTO;
import vn.edupiaclass.springlearning.service.PaymentService;

@RestController
@RequestMapping(path = "/api/payments")
@Slf4j
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;


    @PostMapping
    @Idempotent
    public ResponseEntity<?> processPayment(
            @RequestBody PaymentDTO paymentDto,
            @RequestParam(name = "idempotencyKey") String idempotencyKey
    ) {
        paymentService.process(paymentDto);
        return ResponseEntity.ok().build();
    }
}
