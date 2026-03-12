package co.fm.common.framework.exception;

public class AuthenticationException extends RuntimeException{
    private static final String DEFAULT_MESSAGE = "Authentication Error.";

    public AuthenticationException(){
        super(DEFAULT_MESSAGE);
    }
    public AuthenticationException(String message){
        super(message);
    }
    public AuthenticationException(Throwable cause){
        super(cause);
    }
    public AuthenticationException(String message,Throwable cause){
        super(message,cause);
    }
}
