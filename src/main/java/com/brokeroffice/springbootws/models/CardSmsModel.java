package com.brokeroffice.springbootws.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
    public class CardSmsModel {
    public Long bet_id;
    public String phone;
    public String game_Id;
    public Double amount;
    public Integer winner;
    public Integer losser;
    }

