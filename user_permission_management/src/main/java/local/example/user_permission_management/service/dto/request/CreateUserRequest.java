package local.example.user_permission_management.service.dto.request;

import local.example.user_permission_management.domain.enumeration.Gender;

public class CreateUserRequest {
    private String userName;
    private String fullName;
    private String email;
    private String password;
    private Gender gender;

    public CreateUserRequest() {
    }

    public CreateUserRequest(String userName, String fullName, String email, String password, Gender gender) {
        this.userName = userName;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.gender = gender;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }
}