package vn.edupiaclass.springlearning.dto;

import lombok.Data;

@Data
public class PaymentDTO {
    String senderId;
    String receiverId;
    String amount;
}
