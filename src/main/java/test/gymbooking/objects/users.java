package test.gymbooking.objects;

import java.util.Date;

public class users {
    private int id;
    private String name;
    private String email;
    private String password;
    private Date ngaytao;
    private String role;

    public users() {
    }

    public users(int id, String name, String email, String password, java.sql.Date ngaytao, String role) {
        this.id=id;
        this.name=name;
        this.email=email;
        this.password=password;
        this.ngaytao=ngaytao;
        this.role=role;
    }
    //Get

    public int getId() {
        return id;
    }

    public Date getNgaytao() {
        return ngaytao;
    }
    public String getName()
    {
        return name;
    }
    public String getEmail()
    {
        return email;
    }
    public String getPassword()
    {
        return password;
    }
    public String getRole()
    {
        return role;
    }

    //Set

    public void setId(int id )
    {
        this.id=id;
    }
    public void setName(String name)
    {
        this.name=name;
    }
    public void setEmail(String email)
    {
        this.email=email;
    }
    public void setPassword(String password)
    {
        this.password=password;
    }
    public void setNgaytao(Date ngaytao)
    {
        this.ngaytao=ngaytao;
    }
    public void setNgaytao(String ngaytao)
    {
        this.ngaytao=java.sql.Date.valueOf(ngaytao);
    }
    public void setRole(String role)
    {
        this.role=role;
    }

}
