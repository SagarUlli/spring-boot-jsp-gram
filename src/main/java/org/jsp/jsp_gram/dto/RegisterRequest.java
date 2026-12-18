package org.jsp.jsp_gram.dto;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

	@NotBlank(message = "First name is required")
	private String firstname;
	@NotBlank(message = "Last name is required")
	private String lastname;
	@NotBlank(message = "Email is required")
	@Email(message = "Enter a valid email")
	private String email;
	@NotBlank(message = "Mobile is required")
	@Pattern(regexp = "\\d{10}", message = "Mobile must be 10 digits")
	private String mobile;
	private String gender;
	@NotBlank(message = "Username is required")
	@Size(min = 3, max = 30, message = "Username must be 3-30 characters")
	private String username;
	@NotBlank(message = "Password is required")
	@Size(min = 8, max = 72, message = "Password must be 8-72 characters")
	private String password;
	@NotBlank(message = "Confirm your password")
	private String confirmPassword;

}