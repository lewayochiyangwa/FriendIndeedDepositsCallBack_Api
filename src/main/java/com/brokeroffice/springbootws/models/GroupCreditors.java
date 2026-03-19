package com.brokeroffice.springbootws.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupCreditors {
    public long userId;
    public double amount;
    public String imgUrl;
    public String username;
    public String offsetDate;
    public String loanStatus;

    public BigDecimal amount2;
    public BigDecimal debit;
    public BigDecimal credit;

}
