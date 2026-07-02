package cinema.common;

import java.io.Serializable;

public class User implements Serializable {
    private final String userId;
    private final String username;
    private final String password;
    private final UserRole role;

    public User(String userId, String username, String password, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }
}

