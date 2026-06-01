package local.example.user_permission_management.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserLoginResponse {
    @JsonProperty("access_token")
    private String accessToken;
    private UserInfo user;

    public UserLoginResponse() {
    }

    public UserLoginResponse(String accessToken, UserInfo user) {
        this.accessToken = accessToken;
        this.user = user;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    public static class UserInfo {
        private long id;
        private String email;
        private Long roleId;
        private String roleName;
        private String userName;

        public UserInfo() {
        }

        public UserInfo(long id, String email, Long roleId, String roleName, String userName) {
            this.id = id;
            this.email = email;
            this.roleId = roleId;
            this.roleName = roleName;
            this.userName = userName;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Long getRoleId() {
            return roleId;
        }

        public void setRoleId(long roleId) {
            this.roleId = roleId;
        }

        public String getRoleName() {
            return roleName;
        }

        public void setRoleName(String roleName) {
            this.roleName = roleName;
        }

        public String getUserName() {
            return userName;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }
    }
}