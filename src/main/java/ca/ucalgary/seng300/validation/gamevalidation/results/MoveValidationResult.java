package ca.ucalgary.seng300.validation.gamevalidation.results;

import ca.ucalgary.seng300.validation.gamevalidation.enums.ValidationErrorCode;

public class MoveValidationResult {

    private boolean isValid;
    private ValidationErrorCode errorCode;
    private String message;

    public MoveValidationResult(boolean isValid, ValidationErrorCode errorCode, String message) {
        this.isValid = isValid;
        this.errorCode = errorCode;
        this.message = message;
    }

    public boolean isValid() { return isValid; }

    public ValidationErrorCode getErrorCode() { return errorCode; }

    public String getMessage() { return message; }


}
