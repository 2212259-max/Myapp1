package pk.edu.zab.model;

public class UserModel {
    private int id;
    private String username;
    private String password;
    private String email;
    private String fname;

      // Change from iduser to id

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    // Username
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    // Password
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    // Email
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    // Full Name
    public String getFname() {
        return fname;
    }
    public void setFname(String fname) {
        this.fname = fname;
    }
}
