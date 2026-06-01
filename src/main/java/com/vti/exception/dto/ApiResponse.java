package com.vti.exception.dto;

@lombok.Data

public class ApiResponse<T> {
	private int ErrorCode;
	private String ErrorCodeDescription;
	private T Data;

	public ApiResponse(int errorCode, String errorCodeDescription, T data) {
		super();
		ErrorCode = errorCode;
		ErrorCodeDescription = errorCodeDescription;
		Data = data;
	}

//	public ApiResponse(T data) {
//		super();
//		ErrorCode = 0;
//		ErrorCodeDescription = "lỗi api";
//		Data = data;
//	}

	public int getErrorCode() {
		return ErrorCode;
	}

	public void setErrorCode(int errorCode) {
		ErrorCode = errorCode;
	}

	public String getErrorCodeDescription() {
		return ErrorCodeDescription;
	}

	public void setErrorCodeDescription(String errorCodeDescription) {
		ErrorCodeDescription = errorCodeDescription;
	}

	public T getData() {
		return Data;
	}

	public void setData(T data) {
		Data = data;
	}

}
