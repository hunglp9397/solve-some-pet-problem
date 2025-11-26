package vn.edupiaclass.springlearning.exception;

public class IdempotencyException extends RuntimeException{

    public IdempotencyException(String message) {
        super(message);
    }
}
