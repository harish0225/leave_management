package com.QuantumParadigm.LeaveManagement.ExceptionHandler;

public class LeaveManagementException extends RuntimeException {

   public LeaveManagementException(String message) {
       super(message);
   }

   public LeaveManagementException(String message, Throwable cause) {
       super(message, cause);
   }
}