package com.brokeroffice.springbootws.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@Data
public class GroupCustomLoanRequest implements Serializable {
    private long id;
    private long userId;
    private long group_id;
    private double amount;
    private double calculatedInterest;
    private double interestRate;
    private String repaidStatus;
    private String lenderId;
    private String repaymentDate;
    private String status;
    private Integer tenor;
    private String username;
    private String imgUrl;
    private String phone;

    public GroupCustomLoanRequest(
            long id, long userId, long group_id, double amount,
            double calculatedInterest, double interestRate,
            String repaidStatus, String lenderId, String repaymentDate,
            String status, Integer tenor, String username,
            String imgUrl, String phone) {

        this.id = id;
        this.userId = userId;
        this.group_id = group_id;
        this.amount = amount;
        this.calculatedInterest = calculatedInterest;
        this.interestRate = interestRate;
        this.repaidStatus = repaidStatus;
        this.lenderId = lenderId;
        this.repaymentDate = repaymentDate;
        this.status = status;
        this.tenor = tenor;
        this.username = username;
        this.imgUrl = imgUrl;
        this.phone = phone;
    }
}