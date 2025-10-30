package com.upi.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant timestamp;
    @ManyToOne
    @JoinColumn(name="from_account_id")
    private Account fromAccount;
    @ManyToOne
    @JoinColumn(name="to_account_id")
    private Account toAccount;
    private BigDecimal amount;
    private String reference;
    private String status;

    public Transaction(){}
    public Transaction(Account from, Account to, BigDecimal amount, String reference, String status){
        this.timestamp = Instant.now();
        this.fromAccount = from;
        this.toAccount = to;
        this.amount = amount;
        this.reference = reference;
        this.status = status;
    }
    // getters/setters
    public Long getId(){ return id; }
    public void setId(Long id){ this.id = id; }
    public Instant getTimestamp(){ return timestamp; }
    public void setTimestamp(Instant timestamp){ this.timestamp = timestamp; }
    public Account getFromAccount(){ return fromAccount; }
    public void setFromAccount(Account fromAccount){ this.fromAccount = fromAccount; }
    public Account getToAccount(){ return toAccount; }
    public void setToAccount(Account toAccount){ this.toAccount = toAccount; }
    public BigDecimal getAmount(){ return amount; }
    public void setAmount(BigDecimal amount){ this.amount = amount; }
    public String getReference(){ return reference; }
    public void setReference(String reference){ this.reference = reference; }
    public String getStatus(){ return status; }
    public void setStatus(String status){ this.status = status; }

    @Override public boolean equals(Object o){ if(this==o) return true; if(!(o instanceof Transaction)) return false; Transaction t=(Transaction)o; return Objects.equals(id,t.id); }
    @Override public int hashCode(){ return Objects.hash(id); }
}
