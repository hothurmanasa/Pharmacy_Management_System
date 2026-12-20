package com.demo.exceptions;

public class MedicineException extends Exception {

	public MedicineException(String msg) {
		super(msg);
	}

	public MedicineException(String msg, Throwable cause) {
		super(msg, cause);
	}
}
