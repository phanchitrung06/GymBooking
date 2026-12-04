package test.gymbooking.objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.util.Date;

@Entity
@Table(name = "users")
public class users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Temporal(TemporalType.DATE)
    @Column(name = "ngaytao")
    private Date ngaytao;

    @Column(name = "role")
    private String role;

    public users() {
    }

    public users(Integer id, String name, String email, String password, java.sql.Date ngaytao, String role) {
        this.id=id;
        this.name=name;
        this.email=email;
        this.password=password;
        this.ngaytao=ngaytao;
        this.role=role;
    }
    //Get

    public Integer getId() {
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

    public void setId(Integer id )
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
