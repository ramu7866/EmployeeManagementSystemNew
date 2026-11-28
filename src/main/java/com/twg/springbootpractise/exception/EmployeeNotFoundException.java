package com.twg.springbootpractise.exception;

public class EmployeeNotFoundException extends RuntimeException {

	public EmployeeNotFoundException(String message)  {
		super(message);
	}

}
