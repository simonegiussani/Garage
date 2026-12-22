package it.giussani.officina.service;

/** The answer of a service: the data if everything went well, otherwise the type of error and a message. */
public record Result<T>(boolean ok, T data, ErrorType errorType, String errorMessage) {

    public static <T> Result<T> success(T data) {
        return new Result<>(true, data, null, null);
    }

    public static <T> Result<T> error(ErrorType errorType, String errorMessage) {
        return new Result<>(false, null, errorType, errorMessage);
    }
}
