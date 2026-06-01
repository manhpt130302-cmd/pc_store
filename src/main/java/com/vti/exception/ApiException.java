package com.vti.exception;

public class ApiException extends RuntimeException {
	private final int ErrorCode;

	public ApiException(int errorCode, String message) {
		super(message);
		ErrorCode = errorCode;
	}

	public int getErrorCode() {
		return ErrorCode;
	}

}
