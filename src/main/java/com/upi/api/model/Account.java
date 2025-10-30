package com.upi.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "accounts")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true)
    private String upiId;
    @Column(nullable=false)
    private BigDecimal balance;
    @OneToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    public Account(){}
    public Account(String upiId, BigDecimal balance, User owner){
        this.upiId = upiId;
        this.balance = balance;
        this.owner = owner;
    }
    // getters/setters
    public Long getId(){ return id; }
    public void setId(Long id){ this.id = id; }
    public String getUpiId(){ return upiId; }
    public void setUpiId(String upiId){ this.upiId = upiId; }
    public BigDecimal getBalance(){ return balance; }
    public void setBalance(BigDecimal balance){ this.balance = balance; }
    public User getOwner(){ return owner; }
    public void setOwner(User owner){ this.owner = owner; }

    @Override public boolean equals(Object o){ if(this==o) return true; if(!(o instanceof Account)) return false; Account a=(Account)o; return Objects.equals(id,a.id); }
    @Override public int hashCode(){ return Objects.hash(id); }
}
