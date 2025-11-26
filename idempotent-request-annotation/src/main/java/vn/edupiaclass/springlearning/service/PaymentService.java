package vn.edupiaclass.springlearning.service;

import org.springframework.stereotype.Service;
import vn.edupiaclass.springlearning.dto.PaymentDTO;

@Service
public class PaymentService {
    public void process(final PaymentDTO paymentDto) {
        System.out.println("Dummy Function");
    }
}